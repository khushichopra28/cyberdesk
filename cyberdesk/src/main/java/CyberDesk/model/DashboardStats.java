package CyberDesk.model;

public class DashboardStats {
    private long total;
    private long open;
    private long critical;
    private long resolved;

    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public long getOpen() { return open; }
    public void setOpen(long open) { this.open = open; }
    public long getCritical() { return critical; }
    public void setCritical(long critical) { this.critical = critical; }
    public long getResolved() { return resolved; }
    public void setResolved(long resolved) { this.resolved = resolved; }
}
