package ir.savarban.business.dashboard;

public final class DashboardDtos {
    private DashboardDtos() {}

    public record Summary(long customers, long catalogItems, long serviceOrders) {}
}
