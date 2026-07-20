/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package algorithms;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import model.GanttEntry;
import model.Process;
/**
 *
 * @author nicol
 */
public class RoundRobin {

    public static ArrayList<GanttEntry> schedule(ArrayList<Process> processes, int quantum) {

        if (quantum <= 0) {
            throw new IllegalArgumentException(
                    "Time quantum must be greater than zero.");
        }

        ArrayList<GanttEntry> gantt = new ArrayList<>();

        resetProcesses(processes);

        Queue<Process> readyQueue = new LinkedList<>();

        int currentTime = 0;
        int completed = 0;
        int index = 0;

        processes.sort((a, b) -> Integer.compare(a.getArrivalTime(), b.getArrivalTime()));

        while (completed < processes.size()) {

            while (index < processes.size()
                    && processes.get(index).getArrivalTime() <= currentTime) {

                readyQueue.add(processes.get(index));
                index++;
            }

            if (readyQueue.isEmpty()) {
                currentTime++;
                continue;
            }

            Process current = readyQueue.poll();

            if (!current.isStarted()) {
                current.setStarted(true);
                current.setStartTime(currentTime);
            }

            int execute = Math.min(quantum, current.getRemainingTime());

            int start = currentTime;

            currentTime += execute;

            current.setRemainingTime(
                    current.getRemainingTime() - execute);

            int end = currentTime;

            gantt.add(new GanttEntry(
            current.getId(),
            start,
            end,
            "Q0"));
            
            while (index < processes.size()
                    && processes.get(index).getArrivalTime() <= currentTime) {

                readyQueue.add(processes.get(index));
                index++;
            }

            if (current.getRemainingTime() > 0) {

                readyQueue.add(current);

            } else {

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
