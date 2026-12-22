package com.example.daftarii.data;

import androidx.annotation.Nullable;

import com.example.daftarii.Customer;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * بنية Firestore (نفس firestore.rules):
 *
 *   users/{uid}/customers/{id}     name, phone, dueDate, balance (أغورة long), archived, createdAt
 *   users/{uid}/transactions/{id}  customerId, customerName, type (DEBT|PAYMENT), amount (أغورة long > 0),
 *                                  note, date, archived
 *
 * هاد المكان الوحيد اللي فيه أسماء المسارات والحقول.
 */
final class Db {

    static final String F_NAME = "name";
    static final String F_PHONE = "phone";
    static final String F_DUE = "dueDate";
    static final String F_BALANCE = "balance";
    static final String F_ARCHIVED = "archived";
    static final String F_CREATED = "createdAt";

    static final String F_CUSTOMER_ID = "customerId";
    static final String F_CUSTOMER_NAME = "customerName";
    static final String F_TYPE = "type";
    static final String F_AMOUNT = "amount";
    static final String F_NOTE = "note";
    static final String F_DATE = "date";

    private Db() {}

    @Nullable
    static String uid() {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        return u != null ? u.getUid() : null;
    }

    static FirebaseFirestore fs() {
        return FirebaseFirestore.getInstance();
    }

    static CollectionReference customers(String uid) {
        return fs().collection("users").document(uid).collection("customers");
    }

    static CollectionReference transactions(String uid) {
        return fs().collection("users").document(uid).collection("transactions");
    }

    static Customer toCustomer(DocumentSnapshot d) {
        return new Customer(d.getId(), d.getString(F_NAME), d.getString(F_PHONE),
                lng(d, F_BALANCE), lng(d, F_DUE), lng(d, F_CREATED));
    }

    private static long lng(DocumentSnapshot d, String field) {
        Long v = d.getLong(field);
        return v != null ? v : 0L;
    }
}
