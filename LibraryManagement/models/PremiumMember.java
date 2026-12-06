package LibraryManagement.models;

public class PremiumMember extends Member {
    private static final int PREMIUM_BORROW_LIMIT = 5;

    public PremiumMember(String memberId, String name) {
        super(memberId, name);
    }

    @Override
    public int getMaxBorrowLimit() {
        return PREMIUM_BORROW_LIMIT;
    }
}
