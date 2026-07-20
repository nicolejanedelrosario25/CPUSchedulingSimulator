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
public class MLFQ {

    private static final int QUEUE_COUNT = 4;
    private static final int LAST_QUEUE = 3;

    public static ArrayList<GanttEntry> schedule(
            ArrayList<Process> processes,
            int q0Quantum,
            int q1Quantum,
            int q2Quantum,
            int q3Quantum,
            int allotment) {

        if (q0Quantum <= 0 || q1Quantum <= 0
                || q2Quantum <= 0 || q3Quantum <= 0) {
            throw new IllegalArgumentException(
                    "All time quantum values must be greater than zero.");
        }

        if (allotment <= 0) {
            throw new IllegalArgumentException(
                    "Allotment time must be greater than zero.");
        }

        ArrayList<GanttEntry> gantt = new ArrayList<>();

        resetProcesses(processes);

        processes.sort((a, b) ->
                Integer.compare(a.getArrivalTime(), b.getArrivalTime()));

        int[] quantums = {q0Quantum, q1Quantum, q2Quantum, q3Quantum};

        ArrayList<Queue<ProcessState>> queues = new ArrayList<>();

        for (int i = 0; i < QUEUE_COUNT; i++) {
            queues.add(new LinkedList<ProcessState>());
        }

        int currentTime = 0;
        int completed = 0;
        int nextProcess = 0;

        while (completed < processes.size()) {

            while (nextProcess < processes.size()
                    && processes.get(nextProcess).getArrivalTime()
                    <= currentTime) {

                queues.get(0).add(
                        new ProcessState(processes.get(nextProcess)));

                nextProcess++;
            }

            int currentLevel = getHighestPriorityQueue(queues);

            if (currentLevel == -1) {

                if (nextProcess < processes.size()) {
                    currentTime = processes.get(nextProcess).getArrivalTime();
                }

                continue;
            }

            ProcessState state = queues.get(currentLevel).poll();
            Process current = state.process;

            if (!current.isStarted()) {
                current.setStarted(true);
                current.setStartTime(currentTime);
            }

            int execute = quantums[currentLevel];

            if (currentLevel < LAST_QUEUE) {

                int remainingAllotment = allotment - state.usedAllotment;

                if (remainingAllotment <= 0) {
                    demoteProcess(state, queues);
                    continue;
                }

                execute = Math.min(execute, remainingAllotment);
            }

            execute = Math.min(execute, current.getRemainingTime());

            /*
              A lower-priority process must stop when a new process arrives
              in Q0, because MLFQ always chooses the highest non-empty queue.
             */
            if (currentLevel > 0 && nextProcess < processes.size()) {

                int timeUntilNextArrival =
                        processes.get(nextProcess).getArrivalTime()
                        - currentTime;

                if (timeUntilNextArrival > 0) {
                    execute = Math.min(execute, timeUntilNextArrival);
                }
            }

            int start = currentTime;

            currentTime += execute;

            current.setRemainingTime(
                    current.getRemainingTime() - execute);

            state.usedAllotment += execute;

            int end = currentTime;

            gantt.add(new GanttEntry(
                    current.getId(),
                    start,
                    end,
                    "Q" + currentLevel));

            while (nextProcess < processes.size()
                    && processes.get(nextProcess).getArrivalTime()
                    <= currentTime) {

                queues.get(0).add(
                        new ProcessState(processes.get(nextProcess)));

                nextProcess++;
            }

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

            } else if (currentLevel < LAST_QUEUE
                    && state.usedAllotment >= allotment) {

                demoteProcess(state, queues);

            } else {

                queues.get(currentLevel).add(state);
            }
        }

        return gantt;
    }

    private static int getHighestPriorityQueue(
            ArrayList<Queue<ProcessState>> queues) {

        for (int i = 0; i < queues.size(); i++) {

            if (!queues.get(i).isEmpty()) {
                return i;
            }
        }

        return -1;
    }

    private static void demoteProcess(
            ProcessState state,
            ArrayList<Queue<ProcessState>> queues) {

        if (state.queueLevel < LAST_QUEUE) {
            state.queueLevel++;
        }

        state.usedAllotment = 0;

        queues.get(state.queueLevel).add(state);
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

    private static class ProcessState {

        private Process process;
        private int queueLevel;
        private int usedAllotment;

        public ProcessState(Process process) {
            this.process = process;
            this.queueLevel = 0;
            this.usedAllotment = 0;
        }
    }

}
