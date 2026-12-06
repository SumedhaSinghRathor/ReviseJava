package LibraryManagement.models;

public class StudentMember extends Member {
    private static final int STUDENT_BORROW_LIMIT = 3;

    public StudentMember(String memberId, String name) {
        super(memberId, name);
    }

    @Override
    public int getMaxBorrowLimit() {
        return STUDENT_BORROW_LIMIT;
    }
}
