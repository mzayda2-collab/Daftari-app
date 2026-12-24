package com.example.daftarii.logic;

import com.example.daftarii.Customer;

import java.util.ArrayList;
import java.util.List;

/** البحث بالزباين ومجموع ديونهم. بدون Android، فبينفحص بـ JUnit. */
public final class CustomerList {

    private CustomerList() {}

    /** الزباين اللي اسمهم أو رقمهم فيه النص المكتوب. بحث فاضي = كل الزباين. */
    public static List<Customer> search(List<Customer> customers, String query) {
        String text = normalizeText(query);
        if (text.isEmpty()) return new ArrayList<>(customers);
        // البحث بالرقم بس إذا المكتوب شكله رقم، عشان "محل 5" ما تجيب كل رقم فيه 5
        String phone = Validators.normalizePhone(query);
        boolean looksLikePhone = phone.matches("\\d+");

        List<Customer> out = new ArrayList<>();
        for (Customer c : customers) {
            boolean nameMatches = normalizeText(c.getName()).contains(text);
            boolean phoneMatches = looksLikePhone && c.getPhone() != null && c.getPhone().contains(phone);
            if (nameMatches || phoneMatches) out.add(c);
        }
        return out;
    }

    /** مجموع الديون بالأغورة. اللي رصيده بالسالب (دفع زيادة) ما بينقّص من ديون غيره. */
    public static long totalOwed(List<Customer> customers) {
        long total = 0;
        for (Customer c : customers) total += Math.max(0, c.getBalance());
        return total;
    }

    /**
     * الرقم مستعمل لزبون تاني؟ لما نعدّل زبون، رقمه هو نفسه مش تكرار.
     *
     * @param ownerIds   الزباين اللي عندهم هاد الرقم
     * @param customerId الزبون اللي بنعدّله، أو null لزبون جديد
     */
    public static boolean usedByAnother(List<String> ownerIds, String customerId) {
        for (String id : ownerIds) {
            if (!id.equals(customerId)) return true;
        }
        return false;
    }

    /**
     * بيوحّد الكتابة العربية عشان البحث: "احمد" بتلاقي "أحمد"، و"فاطمه" بتلاقي "فاطمة".
     * وبيشيل التشكيل، وبيصغّر الإنجليزي.
     */
    static String normalizeText(String s) {
        if (s == null) return "";
        return Money.normalizeDigits(s)
                .replaceAll("[\u064B-\u0652\u0640]", "")
                .replaceAll("[أإآ]", "ا")
                .replace('ة', 'ه')
                .replace('ى', 'ي')
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase(java.util.Locale.ROOT);
    }
}
