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
public class SJF {

    public static ArrayList<GanttEntry> schedule(ArrayList<Process> processes) {

        ArrayList<GanttEntry> gantt = new ArrayList<>();

        int completed = 0;
        int currentTime = 0;

        boolean[] finished = new boolean[processes.size()];

        while (completed < processes.size()) {

            int shortest = -1;

            for (int i = 0; i < processes.size(); i++) {

                Process process = processes.get(i);

                if (!finished[i] &&
                    process.getArrivalTime() <= currentTime) {

                    if (shortest == -1 ||
                        process.getBurstTime() <
                        processes.get(shortest).getBurstTime()) {

                        shortest = i;

                    }

                }

            }

            if (shortest == -1) {
                currentTime++;
                continue;
            }

            Process process = processes.get(shortest);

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

            finished[shortest] = true;

            completed++;

        }

        return gantt;

    }

}