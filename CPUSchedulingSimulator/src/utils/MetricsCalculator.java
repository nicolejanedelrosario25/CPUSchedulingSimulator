/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utils;

import java.util.ArrayList;
import model.Process;

/**
 *
 * @author nicol
 */
public class MetricsCalculator {

    public static double getAverageWaitingTime(ArrayList<Process> processes) {

        if (processes.isEmpty()) {
            return 0;
        }

        double total = 0;

        for (Process process : processes) {
            total += process.getWaitingTime();
        }

        return total / processes.size();
    }

    public static double getAverageTurnaroundTime(ArrayList<Process> processes) {

        if (processes.isEmpty()) {
            return 0;
        }

        double total = 0;

        for (Process process : processes) {
            total += process.getTurnaroundTime();
        }

        return total / processes.size();
    }

    public static double getAverageResponseTime(ArrayList<Process> processes) {

        if (processes.isEmpty()) {
            return 0;
        }

        double total = 0;

        for (Process process : processes) {
            total += process.getResponseTime();
        }

        return total / processes.size();
    }

}
