package com.example.daftarii.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.daftarii.Customer;
import com.example.daftarii.logic.CustomerList;
import com.example.daftarii.logic.TransactionType;
import com.example.daftarii.logic.Validators;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** الزباين: users/{uid}/customers. الشاشات بتوصله عن طريق الـ ViewModel. */
public class CustomerRepository {

    public interface Listener<T> {
        void onChanged(T value);
    }

    /** زباين المستخدم الحالي لحظة بلحظة. null إذا ما في مستخدم. لازم remove() لما الشاشة توقف. */
    @Nullable
    public ListenerRegistration listen(@NonNull Listener<List<Customer>> listener,
                                       @NonNull Listener<Exception> onError) {
        String uid = Db.uid();
        if (uid == null) return null;
        return Db.customers(uid).whereEqualTo(Db.F_ARCHIVED, false)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        onError.onChanged(e);
                        return;
                    }
                    List<Customer> out = new ArrayList<>();
                    if (snap != null) {
                        for (DocumentSnapshot d : snap.getDocuments()) out.add(Db.toCustomer(d));
                    }
                    listener.onChanged(out);
                });
    }

    /** زبون واحد لحظة بلحظة. بيرجّع null إذا مش موجود. لازم remove() لما الشاشة توقف. */
    @Nullable
    public ListenerRegistration listenOne(@NonNull String customerId,
                                          @NonNull Listener<Customer> listener,
                                          @NonNull Listener<Exception> onError) {
        String uid = Db.uid();
        if (uid == null) return null;
        return Db.customers(uid).document(customerId).addSnapshotListener((doc, e) -> {
            if (e != null) {
                onError.onChanged(e);
                return;
            }
            listener.onChanged(doc != null && doc.exists() ? Db.toCustomer(doc) : null);
        });
    }

    /**
     * الرقم (بعد التوحيد) مستخدم لزبون تاني؟ الرقم الفاضي ما بينحسب مكرر.
     *
     * @param customerId الزبون اللي بنعدّله (رقمه هو مش تكرار)، أو null لزبون جديد
     */
    public void phoneExists(@Nullable String phone, @Nullable String customerId,
                            @NonNull Listener<Boolean> listener) {
        String uid = Db.uid();
        String p = Validators.normalizePhone(phone);
        if (uid == null || p.isEmpty()) {
            listener.onChanged(false);
            return;
        }
        // 2 بتكفي: ممكن واحد منهم يكون الزبون نفسه
        Db.customers(uid).whereEqualTo(Db.F_PHONE, p).limit(2).get()
                .addOnCompleteListener(t -> {
                    List<String> owners = new ArrayList<>();
                    if (t.isSuccessful() && t.getResult() != null) {
                        for (DocumentSnapshot d : t.getResult().getDocuments()) owners.add(d.getId());
                    }
                    listener.onChanged(CustomerList.usedByAnother(owners, customerId));
                });
    }

    /** تعديل الاسم والرقم. الرصيد والموعد ما بيتغيّروا. */
    public void updateDetails(@NonNull String customerId, @NonNull String name, @Nullable String phone,
                              @NonNull Listener<Boolean> onDone) {
        String cleanPhone = Validators.normalizePhone(phone);
        Map<String, Object> changes = new HashMap<>();
        changes.put(Db.F_NAME, name.trim());
        changes.put(Db.F_PHONE, cleanPhone.isEmpty() ? null : cleanPhone);
        update(customerId, changes, onDone);
    }

    /** @param dueDate الموعد الجديد، أو 0 بدون موعد */
    public void updateDueDate(@NonNull String customerId, long dueDate, @NonNull Listener<Boolean> onDone) {
        Map<String, Object> changes = new HashMap<>();
        changes.put(Db.F_DUE, dueDate);
        update(customerId, changes, onDone);
    }

    private void update(String customerId, Map<String, Object> changes, Listener<Boolean> onDone) {
        String uid = Db.uid();
        if (uid == null) {
            onDone.onChanged(false);
            return;
        }
        Db.customers(uid).document(customerId).update(changes)
                .addOnCompleteListener(t -> onDone.onChanged(t.isSuccessful()));
    }

    /**
     * زبون جديد. إذا في أول دين، بينحفظ كحركة DEBT بنفس الـ batch،
     * يعني يا بينحفظ الزبون مع الدين، يا ما بينحفظ ولا واحد فيهم.
     *
     * بدون نت Firestore بيحفظ محلياً وبيكمّل لما يرجع النت، فـ onDone ممكن تتأخر.
     */
    public void add(@NonNull String name, @Nullable String phone, long dueDate, long firstDebtAgorot,
                    @NonNull String firstDebtNote, @NonNull Listener<Boolean> onDone) {
        String uid = Db.uid();
        if (uid == null) {
            onDone.onChanged(false);
            return;
        }
        long now = System.currentTimeMillis();
        String cleanName = name.trim();
        String cleanPhone = Validators.normalizePhone(phone);
        DocumentReference customerRef = Db.customers(uid).document();

        Map<String, Object> customer = new HashMap<>();
        customer.put(Db.F_NAME, cleanName);
        customer.put(Db.F_PHONE, cleanPhone.isEmpty() ? null : cleanPhone);
        customer.put(Db.F_DUE, dueDate);
        customer.put(Db.F_BALANCE, firstDebtAgorot);
        customer.put(Db.F_ARCHIVED, false);
        customer.put(Db.F_CREATED, now);

        WriteBatch batch = Db.fs().batch();
        batch.set(customerRef, customer);
        if (firstDebtAgorot > 0) {
            Map<String, Object> debt = new HashMap<>();
            debt.put(Db.F_CUSTOMER_ID, customerRef.getId());
            debt.put(Db.F_CUSTOMER_NAME, cleanName);
            debt.put(Db.F_TYPE, TransactionType.DEBT.name());
            debt.put(Db.F_AMOUNT, firstDebtAgorot);
            debt.put(Db.F_NOTE, firstDebtNote);
            debt.put(Db.F_DATE, now);
            debt.put(Db.F_ARCHIVED, false);
            batch.set(Db.transactions(uid).document(), debt);
        }
        batch.commit().addOnCompleteListener(t -> onDone.onChanged(t.isSuccessful()));
    }
}
