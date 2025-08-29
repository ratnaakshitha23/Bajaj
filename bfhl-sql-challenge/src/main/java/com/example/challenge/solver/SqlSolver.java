package com.example.challenge.solver;

public class SqlSolver {

    private static final String QUESTION_1_SQL =
            "/* Q1 final answer goes here */\nSELECT 1;";
    private static final String QUESTION_2_SQL =
            "/* Q2 final answer goes here */\nSELECT 2;";

    
    public static boolean isOddQuestion(String regNo) {
        if (regNo == null) return false;
        String digits = regNo.replaceAll("\\D+", "");
        if (digits.length() < 2) {
        
            int last = Integer.parseInt(digits);
            return (last % 2) == 1;
        }
        int lastTwo = Integer.parseInt(digits.substring(digits.length() - 2));
        return (lastTwo % 2) == 1;
    }

    public static String getFinalSqlForRegNo(String regNo) {
        return isOddQuestion(regNo) ? QUESTION_1_SQL : QUESTION_2_SQL;
    }
}
