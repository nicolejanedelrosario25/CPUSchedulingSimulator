/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utils;

import java.util.ArrayList;
import model.GanttEntry;

/**
 *
 * @author nicol
 */
public class GanttChart {

    public static void display(ArrayList<GanttEntry> gantt) {

        System.out.println("\n================ GANTT CHART ================\n");

        if (gantt.isEmpty()) {
            System.out.println("No Gantt chart entries to display.");
            return;
        }

        for (GanttEntry entry : gantt) {
            System.out.print("--------");
        }
        System.out.println("-");

        for (GanttEntry entry : gantt) {
            System.out.printf("| %s(%s) ",
        entry.getProcessId(),
        entry.getQueue());
        }
        System.out.println("|");

        for (GanttEntry entry : gantt) {
            System.out.print("--------");
        }
        System.out.println("-");

        System.out.print(gantt.get(0).getStartTime());

        for (GanttEntry entry : gantt) {
            System.out.printf("%8d", entry.getEndTime());
        }

        System.out.println();

    }

}
