/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utils;

import java.util.ArrayList;
import model.Process;
import model.GanttEntry;

/**
 *
 * @author nicol
 */
public class OutputPrinter {

    public static void display(ArrayList<Process> processes,
                           ArrayList<GanttEntry> gantt) {

        System.out.println("\n================ RESULT ================\n");

        System.out.printf("%-5s %-5s %-5s %-5s %-5s %-5s %-5s%n",
                "PID", "AT", "BT", "CT", "TAT", "WT", "RT");

        for (Process process : processes) {

            System.out.printf("%-5s %-5d %-5d %-5d %-5d %-5d %-5d%n",
                    process.getId(),
                    process.getArrivalTime(),
                    process.getBurstTime(),
                    process.getCompletionTime(),
                    process.getTurnaroundTime(),
                    process.getWaitingTime(),
                    process.getResponseTime());

        }

        System.out.println("\nAverage Waiting Time     : "
                + String.format("%.2f",
                MetricsCalculator.getAverageWaitingTime(processes)));

        System.out.println("Average Turnaround Time : "
                + String.format("%.2f",
                MetricsCalculator.getAverageTurnaroundTime(processes)));

        System.out.println("Average Response Time   : "
                + String.format("%.2f",
                MetricsCalculator.getAverageResponseTime(processes)));

        GanttChart.display(gantt);

    }

}