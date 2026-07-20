/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package algorithms;

import java.util.ArrayList;
import model.GanttEntry;
import model.Process;
/**
 *
 * @author nicol
 */
public class SRTF {

    public static ArrayList<GanttEntry> schedule(ArrayList<Process> processes) {

        ArrayList<GanttEntry> gantt = new ArrayList<>();

        resetProcesses(processes);

        int completed = 0;
        int currentTime = 0;

        while (completed < processes.size()) {

            Process current = null;

            for (Process process : processes) {

                if (process.getArrivalTime() <= currentTime
                        && process.getRemainingTime() > 0) {

                    if (current == null ||
                            process.getRemainingTime() <
                            current.getRemainingTime()) {

                        current = process;

                    }

                }

            }

            if (current == null) {
                currentTime++;
                continue;
            }

            // First response
            if (!current.isStarted()) {

                current.setStarted(true);
                current.setStartTime(currentTime);

            }

            int start = currentTime;

            current.setRemainingTime(
                    current.getRemainingTime() - 1);

            currentTime++;

            int end = currentTime;

            gantt.add(new GanttEntry(
            current.getId(),
            start,
            end,
            "Q0"));

            if (current.getRemainingTime() == 0) {

                completed++;

                current.setCompletionTime(end);

                current.setTurnaroundTime(
                        end - current.getArrivalTime());

                current.setWaitingTime(
                        current.getTurnaroundTime()
                        - current.getBurstTime());

                current.setResponseTime(
                        current.getStartTime()
                        - current.getArrivalTime());

            }

        }

        return gantt;

    }

    private static void resetProcesses(ArrayList<Process> processes) {

        for (Process process : processes) {

            process.setRemainingTime(process.getBurstTime());
            process.setStarted(false);
            process.setStartTime(-1);
            process.setCompletionTime(0);
            process.setTurnaroundTime(0);
            process.setWaitingTime(0);
            process.setResponseTime(0);
        }
    }

}
