package kopmaku;

/** Pembungkus error database agar tidak perlu try-catch SQLException di mana-mana. */
class DbException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    DbException(String msg) { super(msg); }
    DbException(Throwable t) { super(t.getMessage(), t); }
}
