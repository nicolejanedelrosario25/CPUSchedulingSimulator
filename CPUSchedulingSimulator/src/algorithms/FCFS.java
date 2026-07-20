/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package algorithms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import model.Process;
import model.GanttEntry;
/**
 *
 * @author nicol
 */
public class FCFS {

    public static ArrayList<GanttEntry> schedule(ArrayList<Process> processes) {

        ArrayList<GanttEntry> gantt = new ArrayList<>();

        Collections.sort(processes,
                Comparator.comparingInt(Process::getArrivalTime));

        int currentTime = 0;

        for (Process process : processes) {

            if (currentTime < process.getArrivalTime()) {
                currentTime = process.getArrivalTime();
            }

            int start = currentTime;

            currentTime += process.getBurstTime();

            int end = currentTime;

           gantt.add(new GanttEntry(
            process.getId(),
            start,
            end,
            "Q0"));

            process.setCompletionTime(end);

            process.setTurnaroundTime(
                    end - process.getArrivalTime());

            process.setWaitingTime(
                    process.getTurnaroundTime()
                    - process.getBurstTime());

            process.setResponseTime(
                    process.getWaitingTime());

        }

        return gantt;

    }

}