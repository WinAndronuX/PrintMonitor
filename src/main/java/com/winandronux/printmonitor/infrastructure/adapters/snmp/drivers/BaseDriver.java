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

    protected final String ipAddress;
    protected final int port;
    protected final String readOnlyCommunity;

    private static final String OID_DEVICE_DESCRIPTION = "1.3.6.1.2.1.25.3.2.1.3.1";
    private static final String OID_SERIAL_NUMBER = "1.3.6.1.2.1.43.5.1.1.17.1";
    private static final String OID_DEVICE_STATUS = "1.3.6.1.2.1.25.3.2.1.5.1";

    private static final String OID_SUPPLIES_TYPE = "1.3.6.1.2.1.43.11.1.1.5";
    private static final String OID_SUPPLIES_DESCRIPTION = "1.3.6.1.2.1.43.11.1.1.6";
    private static final String OID_SUPPLIES_MAX_CAPACITY = "1.3.6.1.2.1.43.11.1.1.8";
    private static final String OID_SUPPLIES_LEVEL = "1.3.6.1.2.1.43.11.1.1.9";

    private static final String OID_ALERT_CODE = "1.3.6.1.2.1.43.18.1.1.7";

    public BaseDriver(Printer printer) {
        this.ipAddress = printer.ipAddress();
        this.port = printer.snmp().port();
        this.readOnlyCommunity = printer.snmp().readOnlyCommunity();
    }

    @Override
    public Optional<String> getModel() {
        String model = snmpGetString(OID_DEVICE_DESCRIPTION);
        return "Unknown".equals(model) ? Optional.empty() : Optional.of(model);
    }

    @Override
    public Optional<String> getSerialNumber() {
        String serial = snmpGetString(OID_SERIAL_NUMBER);
        return "Unknown".equals(serial) ? Optional.empty() : Optional.of(serial);
    }

    @Override
    public Optional<PrinterStatus> getStatus() {
        try {
            Variable var = snmpGet(OID_DEVICE_STATUS);
            if (var == null || var.isException() || var instanceof Null) {
                return Optional.of(PrinterStatus.UNKNOWN);
            }
            
            long deviceStatus = var.toLong();
            System.out.println("[SNMP] Status code: " + deviceStatus);
            return Optional.of(
                switch ((int) deviceStatus) {
                    case 2, 4 -> PrinterStatus.ONLINE;
                    case 3 -> PrinterStatus.WARNING;
                    case 5 -> PrinterStatus.ERROR;
                    default -> PrinterStatus.UNKNOWN;
                }
            );
        } catch (Exception e) {
            return Optional.of(PrinterStatus.UNKNOWN);
        }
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
            try {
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

                // Compatibilidad: Reemplazo de Math.clamp
                percentage = Math.max(0, Math.min(100, percentage));
                consumables.add(new Consumable(type, name, percentage));
            } catch (Exception e) {}
        }
        return consumables;
    }

    private ConsumableType mapConsumableType(int typeId) {
        return switch (typeId) {
            case 3, 10 -> ConsumableType.TONER;
            case 4, 11 -> ConsumableType.WASTE_TONER;
            case 5, 12, 13 -> ConsumableType.INK;
            case 6, 14 -> ConsumableType.PRINT_HEAD;
            case 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27 -> ConsumableType.PAPER;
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
            try {
                int code = row[0].toInt();
                System.out.println("[SNMP] Alert code found: " + code);
                PrinterAlert alert = mapAlertCode(code);
                if (alert != null && !alerts.contains(alert)) {
                    alerts.add(alert);
                }
            } catch (Exception e) {}
        }
        return alerts;
    }

    private PrinterAlert mapAlertCode(int code) {
        return switch (code) {
            case 8 -> PrinterAlert.OFFLINE;
            case 501, 502, 503, 504, 505, 506, 507 -> PrinterAlert.PAPER_JAM;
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
    }

    protected List<Variable[]> snmpGetTable(String... oids) {
        OID[] columnOids = new OID[oids.length];
        for (int i = 0; i < oids.length; i++) columnOids[i] = new OID(oids[i]);

        try (TransportMapping<UdpAddress> transport = new DefaultUdpTransportMapping();
             Snmp snmp = new Snmp(transport)) {
            transport.listen();
            TableUtils tableUtils = new TableUtils(snmp, new DefaultPDUFactory());
            List<TableEvent> events = tableUtils.getTable(getTarget(), columnOids, null, null);

            List<Variable[]> rows = new ArrayList<>();
            for (TableEvent event : events) {
                if (event.isError()) {
                    System.err.println("[SNMP] Table error: " + event.getErrorMessage());
                    continue;
                }
                if (event.getColumns() != null) {
                    Variable[] row = new Variable[event.getColumns().length];
                    for (int i = 0; i < event.getColumns().length; i++) {
                        VariableBinding vb = event.getColumns()[i];
                        row[i] = (vb != null) ? vb.getVariable() : new Null();
                    }
                    rows.add(row);
                }
            }
            return rows;
        } catch (IOException e) {
            System.err.println("[SNMP] Connection error in table walk: " + e.getMessage());
            return List.of();
        }
    }

    private CommunityTarget<UdpAddress> getTarget() {
        CommunityTarget<UdpAddress> target = new CommunityTarget<>();
        target.setCommunity(new OctetString(this.readOnlyCommunity));
        target.setAddress(new UdpAddress(this.ipAddress + "/" + this.port));
        target.setRetries(2);
        target.setTimeout(2500);
        target.setVersion(SnmpConstants.version2c);
        return target;
    }

    protected Variable snmpGet(String oid) {
        System.out.println("[SNMP] GET OID: " + oid);
        try (TransportMapping<UdpAddress> transport = new DefaultUdpTransportMapping();
             Snmp snmp = new Snmp(transport)) {
            transport.listen();

            PDU pdu = new PDU();
            pdu.add(new VariableBinding(new OID(oid)));
            pdu.setType(PDU.GET);

            ResponseEvent<UdpAddress> response = snmp.get(pdu, getTarget());
            if (response != null && response.getResponse() != null) {
                // Compatibilidad: get(0) en lugar de getFirst()
                Variable var = response.getResponse().getVariableBindings().get(0).getVariable();
                if (!var.isException() && !(var instanceof Null)) return var;
            }

            // Fallback a GETNEXT
            pdu.setType(PDU.GETNEXT);
            response = snmp.getNext(pdu, getTarget());
            if (response != null && response.getResponse() != null) {
                VariableBinding vb = response.getResponse().getVariableBindings().get(0);
                if (vb.getOid().toString().startsWith(oid)) {
                    return vb.getVariable();
                }
            }
            return new Null();
        } catch (IOException e) {
            System.err.println("[SNMP] Connection error in GET: " + e.getMessage());
            return new Null();
        }
    }

    protected long snmpGetNumber(String oid) {
        Variable var = snmpGet(oid);
        return (var instanceof Null || var.isException()) ? 0L : var.toLong();
    }

    protected String snmpGetString(String oid) {
        Variable var = snmpGet(oid);
        return (var instanceof Null || var.isException()) ? "Unknown" : var.toString();
    }
}
