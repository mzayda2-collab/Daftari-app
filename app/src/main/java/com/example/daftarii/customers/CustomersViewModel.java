package com.example.daftarii.customers;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.daftarii.Customer;
import com.example.daftarii.R;
import com.example.daftarii.data.CustomerRepository;
import com.example.daftarii.logic.CustomerList;
import com.example.daftarii.util.Event;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.Collections;
import java.util.List;

/** قائمة الزباين بالرئيسية: البحث، ومجموع الديون. الحالة بتنحسب بالـ adapter من CustomerStatus. */
public class CustomersViewModel extends ViewModel {

    private final CustomerRepository repo = new CustomerRepository();

    /** null لحد ما توصل القائمة أول مرة. */
    private List<Customer> all;
    private String query = "";

    private final MutableLiveData<List<Customer>> customers = new MutableLiveData<>();
    private final MutableLiveData<Long> totalOwed = new MutableLiveData<>(0L);
    /** نص الشاشة الفاضية، أو null إذا في زباين. */
    private final MutableLiveData<Integer> emptyText = new MutableLiveData<>();
    private final MutableLiveData<Event<Integer>> message = new MutableLiveData<>();
    private ListenerRegistration registration;

    /** الزباين بعد البحث. */
    public LiveData<List<Customer>> getCustomers() { return customers; }
    /** مجموع ديون كل الزباين بالأغورة. ما بيتأثر بالبحث. */
    public LiveData<Long> getTotalOwed() { return totalOwed; }
    public LiveData<Integer> getEmptyText() { return emptyText; }
    public LiveData<Event<Integer>> getMessage() { return message; }

    /** بـ onStart: بنبلّش نسمع للتغييرات. الأحدث فوق. */
    public void start() {
        stop();
        registration = repo.listen(list -> {
            Collections.sort(list, (a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
            all = list;
            totalOwed.setValue(CustomerList.totalOwed(list));
            show();
        }, error -> message.setValue(new Event<>(R.string.load_failed)));
    }

    public void search(String text) {
        query = text == null ? "" : text;
        show();
    }

    private void show() {
        if (all == null) return;
        List<Customer> found = CustomerList.search(all, query);
        customers.setValue(found);
        if (all.isEmpty()) emptyText.setValue(R.string.customers_empty);
        else emptyText.setValue(found.isEmpty() ? R.string.search_no_results : null);
    }

    /** بـ onStop: بنوقف، عشان ما نضل نقرأ والشاشة مسكّرة. */
    public void stop() {
        if (registration != null) registration.remove();
        registration = null;
    }

    @Override
    protected void onCleared() {
        stop();
    }
}
