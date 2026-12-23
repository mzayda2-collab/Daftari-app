package com.example.daftarii.logic;

import static org.junit.Assert.assertEquals;

import com.example.daftarii.Customer;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** معايير القصة #9: البحث بجزء من الاسم أو الرقم، ومجموع الديون. */
public class CustomerListTest {

    private static final List<Customer> ALL = Arrays.asList(
            customer("أحمد خليل", "0591234567", 4550),
            customer("فاطمة علي", "0567654321", 10000),
            customer("Sami Market 5", null, -300));

    private static Customer customer(String name, String phone, long balance) {
        return new Customer(name, name, phone, balance, 0, 0);
    }

    private static List<String> names(String query) {
        List<String> out = new ArrayList<>();
        for (Customer c : CustomerList.search(ALL, query)) out.add(c.getName());
        return out;
    }

    @Test
    public void emptySearch_showsEveryone() {
        assertEquals(3, names("").size());
        assertEquals(3, names("   ").size());
        assertEquals(3, names(null).size());
    }

    @Test
    public void partOfName() {
        assertEquals(Collections.singletonList("أحمد خليل"), names("خلي"));
        assertEquals(Collections.singletonList("Sami Market 5"), names("sami"));
    }

    @Test
    public void arabicSpellingVariants() {
        assertEquals(Collections.singletonList("أحمد خليل"), names("احمد"));
        assertEquals(Collections.singletonList("فاطمة علي"), names("فاطمه"));
        assertEquals(Collections.singletonList("أحمد خليل"), names("أَحمد"));
    }

    @Test
    public void partOfPhone() {
        assertEquals(Collections.singletonList("أحمد خليل"), names("0591"));
        assertEquals(Collections.singletonList("فاطمة علي"), names("4321"));
        assertEquals(Collections.singletonList("أحمد خليل"), names("٠٥٩١"));
        assertEquals(Collections.singletonList("أحمد خليل"), names("+970 59"));
    }

    @Test
    public void textWithNumber_searchesNamesOnly() {
        assertEquals(Collections.singletonList("Sami Market 5"), names("market 5"));
    }

    @Test
    public void noMatch() {
        assertEquals(0, names("محمود").size());
    }

    @Test
    public void totalOwed_ignoresNegativeBalances() {
        assertEquals(14550, CustomerList.totalOwed(ALL));
        assertEquals(0, CustomerList.totalOwed(Collections.<Customer>emptyList()));
    }
}
