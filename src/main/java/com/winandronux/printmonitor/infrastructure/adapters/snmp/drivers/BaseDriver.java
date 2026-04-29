package com.winandronux.printmonitor.infrastructure.adapters.snmp.drivers;

import com.winandronux.printmonitor.domain.model.Consumable;
import com.winandronux.printmonitor.domain.model.ConsumableType;
import com.winandronux.printmonitor.domain.model.Printer;
import com.winandronux.printmonitor.domain.model.PrinterAlert;
import com.winandronux.printmonitor.domain.model.PrinterStatus;
import com.winandronux.printmonitor.domain.port.out.Driver;
import com.winandronux.printmonitor.infrastructure.adapters.snmp.exceptions.SnmpConnectionException;
import com.winandronux.printmonitor.infrastructure.adapters.snmp.exceptions.SnmpProtocolException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.snmp4j.*;
import org.snmp4j.event.ResponseEvent;
import org.snmp4j.mp.SnmpConstants;
import org.snmp4j.smi.*;
import org.snmp4j.transport.DefaultUdpTransportMapping;
import org.snmp4j.util.DefaultPDUFactory;
import org.snmp4j.util.TableEvent;
import org.snmp4j.util.TableUtils;

public class BaseDriver implements Driver {

    private final String ipAddress;
    private final int port;
    private final String readOnlyCommunity;

    private static final String OID_DEVICE_DESCRIPTION =
        "1.3.6.1.2.1.25.3.2.1.3.1";
    private static final String OID_SERIAL_NUMBER = "1.3.6.1.2.1.43.5.1.1.17.1";
    private static final String OID_DEVICE_STATUS = "1.3.6.1.2.1.25.3.2.1.5.1";

    private static final String OID_SUPPLIES_TYPE = "1.3.6.1.2.1.43.11.1.1.5";
    private static final String OID_SUPPLIES_DESCRIPTION =
        "1.3.6.1.2.1.43.11.1.1.6";
    private static final String OID_SUPPLIES_MAX_CAPACITY =
        "1.3.6.1.2.1.43.11.1.1.8";
    private static final String OID_SUPPLIES_LEVEL = "1.3.6.1.2.1.43.11.1.1.9";

    private static final String OID_ALERT_CODE = "1.3.6.1.2.1.43.18.1.1.7";

    public BaseDriver(Printer printer) {
        this.ipAddress = printer.ipAddress();
        this.port = printer.snmp().port();
        this.readOnlyCommunity = printer.snmp().readOnlyCommunity();
    }

    @Override
    public Optional<String> getModel() {
        return Optional.of(snmpGetString(OID_DEVICE_DESCRIPTION));
    }

    @Override
    public Optional<String> getSerialNumber() {
        return Optional.of(snmpGetString(OID_SERIAL_NUMBER));
    }

    @Override
    public Optional<PrinterStatus> getStatus() {
        long deviceStatus = snmpGetNumber(OID_DEVICE_STATUS);
        // hrDeviceStatus: 1:unknown, 2:running, 3:warning, 4:testing, 5:down
        return Optional.of(
            switch ((int) deviceStatus) {
                case 2, 4 -> PrinterStatus.ONLINE;
                case 3 -> PrinterStatus.WARNING;
                case 5 -> PrinterStatus.ERROR;
                default -> PrinterStatus.UNKNOW;
            }
        );
    }

    @Override
    public List<Consumable> getConsumables() {
        List<Consumable> consumables = new ArrayList<>();
        List<Variable[]> rows = snmpGetTable(
            OID_SUPPLIES_TYPE,
            OID_SUPPLIES_DESCRIPTION,
            OID_SUPPLIES_MAX_CAPACITY,
            OID_SUPPLIES_LEVEL
        );

        for (Variable[] row : rows) {
            int typeId = row[0].toInt();
            String name = row[1].toString();
            long max = row[2].toLong();
            long level = row[3].toLong();

            ConsumableType type = mapConsumableType(typeId);
            double percentage;

            if (level == -3) percentage = 0;
            else if (level == -2) percentage = 100;
            else if (max > 0) percentage = ((level * 100.0) / max);
            else percentage = 0;

            consumables.add(
                new Consumable(type, name, Math.clamp(percentage, 0, 100))
            );
        }
        return consumables;
    }

    private ConsumableType mapConsumableType(int typeId) {
        return switch (typeId) {
            case 3, 10 -> ConsumableType.TONER;
            case 4, 11 -> ConsumableType.WASTE_TONER;
            case 5, 12, 13 -> ConsumableType.INK;
            case 6, 14 -> ConsumableType.PRINT_HEAD;
            case
                17,
                18,
                19,
                20,
                21,
                22,
                23,
                24,
                25,
                26,
                27 -> ConsumableType.PAPER;
            case 30 -> ConsumableType.FUSER;
            case 31 -> ConsumableType.DEVELOPER;
            default -> ConsumableType.OTHER;
        };
    }

    @Override
    public List<PrinterAlert> getAlerts() {
        List<PrinterAlert> alerts = new ArrayList<>();
        List<Variable[]> rows = snmpGetTable(OID_ALERT_CODE);

        for (Variable[] row : rows) {
            int code = row[0].toInt();

            PrinterAlert alert = switch (code) {
                case 8 -> PrinterAlert.OFFLINE;
                case
                    501,
                    502,
                    503,
                    504,
                    505,
                    506,
                    507 -> PrinterAlert.PAPER_JAM;
                case 601 -> PrinterAlert.SERVICE_REQUIRED;
                case 801, 802, 803, 804, 805 -> PrinterAlert.LOW_PAPER;
                case 901 -> PrinterAlert.NO_PAPER;
                case 1101, 1102 -> PrinterAlert.LOW_INK;
                case 1104 -> PrinterAlert.LOW_TONER;
                case 3, 5, 301 -> PrinterAlert.COVER_OPEN;
                case 4 -> PrinterAlert.DOOR_OPEN;
                case 1001, 1002 -> PrinterAlert.OUTPUT_TRAY_FULL;
                default -> null;
            };

            if (alert != null && !alerts.contains(alert)) {
                alerts.add(alert);
            }
        }
        return alerts;
    }

    protected List<Variable[]> snmpGetTable(String... oids) {
        OID[] columnOids = new OID[oids.length];
        for (int i = 0; i < oids.length; i++) {
            columnOids[i] = new OID(oids[i]);
        }

        try (
            TransportMapping<UdpAddress> transport =
                new DefaultUdpTransportMapping();
            Snmp snmp = new Snmp(transport)
        ) {
            transport.listen();
            TableUtils tableUtils = new TableUtils(
                snmp,
                new DefaultPDUFactory()
            );
            List<TableEvent> events = tableUtils.getTable(
                getTarget(),
                columnOids,
                null,
                null
            );

            List<Variable[]> rows = new ArrayList<>();
            for (TableEvent event : events) {
                if (event.isError()) {
                    throw new SnmpProtocolException(
                        "Table walk error: " + event.getErrorMessage()
                    );
                }
                if (event.getColumns() != null) {
                    Variable[] row = new Variable[event.getColumns().length];
                    for (int i = 0; i < event.getColumns().length; i++) {
                        row[i] = event.getColumns()[i].getVariable();
                    }
                    rows.add(row);
                }
            }
            return rows;
        } catch (IOException e) {
            throw new SnmpConnectionException(ipAddress, e);
        }
    }

    private CommunityTarget<UdpAddress> getTarget() {
        CommunityTarget<UdpAddress> target = new CommunityTarget<>();
        target.setCommunity(new OctetString(this.readOnlyCommunity));
        target.setAddress(new UdpAddress(this.ipAddress + "/" + this.port));
        target.setRetries(2);
        target.setTimeout(1500);
        target.setVersion(SnmpConstants.version2c);
        return target;
    }

    private Variable snmpGet(String oid) {
        try (
            TransportMapping<UdpAddress> transport =
                new DefaultUdpTransportMapping();
            Snmp snmp = new Snmp(transport)
        ) {
            transport.listen();

            PDU pdu = new PDU();
            pdu.add(new VariableBinding(new OID(oid)));
            pdu.setType(PDU.GET);

            ResponseEvent<UdpAddress> response = snmp.get(pdu, getTarget());

            var bindings = getVariableBindings(oid, response);

            return bindings.getFirst().getVariable();
        } catch (IOException e) {
            throw new SnmpConnectionException(ipAddress, e);
        }
    }

    private List<? extends VariableBinding> getVariableBindings(String oid, ResponseEvent<UdpAddress> response) {
        if (response == null || response.getResponse() == null) {
            throw new SnmpConnectionException(
                "No response from " + ipAddress
            );
        }

        PDU responsePDU = response.getResponse();

        if (responsePDU.getErrorStatus() != PDU.noError) {
            throw new SnmpProtocolException(responsePDU.getErrorStatusText());
        }

        var bindings = responsePDU.getVariableBindings();

        if (bindings.isEmpty()) {
            throw new SnmpProtocolException("No snmp data returned for OID: " + oid);
        }
        return bindings;
    }

    protected long snmpGetNumber(String oid) {
        Variable result = this.snmpGet(oid);

        boolean isNumber =
            result instanceof Integer32 ||
            result instanceof Counter32 ||
            result instanceof Gauge32 ||
            result instanceof TimeTicks ||
            result instanceof Counter64;

        if (!isNumber) throw new SnmpProtocolException("Expected number for OID " + oid + " but got " + result.getClass().getSimpleName());

        return result.toLong();
    }

    protected String snmpGetString(String oid) {
        return this.snmpGet(oid).toString();
    }
}
