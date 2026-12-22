package com.example.daftarii.customers;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.daftarii.Customer;
import com.example.daftarii.R;
import com.example.daftarii.data.CustomerRepository;
import com.example.daftarii.util.Event;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.Collections;
import java.util.List;

/** قائمة الزباين بالرئيسية. البحث والحالة والمجموع بينضافوا هون مع القصة #9. */
public class CustomersViewModel extends ViewModel {

    private final CustomerRepository repo = new CustomerRepository();

    private final MutableLiveData<List<Customer>> customers = new MutableLiveData<>();
    private final MutableLiveData<Event<Integer>> message = new MutableLiveData<>();
    private ListenerRegistration registration;

    public LiveData<List<Customer>> getCustomers() { return customers; }
    public LiveData<Event<Integer>> getMessage() { return message; }

    /** بـ onStart: بنبلّش نسمع للتغييرات. الأحدث فوق. */
    public void start() {
        stop();
        registration = repo.listen(list -> {
            Collections.sort(list, (a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
            customers.setValue(list);
        }, error -> message.setValue(new Event<>(R.string.load_failed)));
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
