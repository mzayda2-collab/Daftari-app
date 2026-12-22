package com.example.daftarii;

/** زبون واحد. الرصيد بالأغورة (long) عشان ما يصير أخطاء كسور: 4550 يعني ₪ 45.50. */
public class Customer {

    private final String id;
    private final String name;
    private final String phone;
    private final long balance;
    private final long dueDate;
    private final long createdAt;

    public Customer(String id, String name, String phone, long balance, long dueDate, long createdAt) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.balance = balance;
        this.dueDate = dueDate;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }

    public String getName() { return name; }

    /** ممكن يكون null: الرقم اختياري. */
    public String getPhone() { return phone; }

    /** الرصيد بالأغورة. موجب = الزبون عليه دين. */
    public long getBalance() { return balance; }

    /** موعد السداد بالميلي ثانية، أو 0 إذا ما في موعد. */
    public long getDueDate() { return dueDate; }

    public long getCreatedAt() { return createdAt; }
}
