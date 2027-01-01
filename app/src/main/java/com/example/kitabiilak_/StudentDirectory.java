package com.example.kitabiilak_;

import java.util.HashMap;
import java.util.Map;

public class StudentDirectory {

    public static class StudentInfo {
        public final String name;
        public final String department;

        public StudentInfo(String name, String department) {
            this.name = name;
            this.department = department;
        }
    }

    private static final Map<String, StudentInfo> DIRECTORY = new HashMap<>();

    static {
        DIRECTORY.put("120220451", new StudentInfo("أحمد النجار", "تكنولوجيا المعلومات"));
        DIRECTORY.put("120220112", new StudentInfo("سارة محمود", "تكنولوجيا المعلومات"));
        DIRECTORY.put("120210890", new StudentInfo("عمر خالد", "الأعمال"));
        DIRECTORY.put("120230345", new StudentInfo("ليلى حسن", "الهندسة"));
        DIRECTORY.put("120220778", new StudentInfo("محمود خليل", "تكنولوجيا المعلومات"));
    }

    public static StudentInfo findById(String studentId) {
        return DIRECTORY.get(studentId);
    }

    public static String getInitials(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) return "ط.ج";
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length >= 2) {
            return parts[0].charAt(0) + "." + parts[1].charAt(0);
        }
        return String.valueOf(parts[0].charAt(0));
    }
}