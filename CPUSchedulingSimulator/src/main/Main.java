/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main;

import java.util.Scanner;
import java.util.ArrayList;
import java.util.Random;
import model.Process;

import algorithms.FCFS;
import algorithms.MLFQ;
import algorithms.SJF;
import algorithms.SRTF;
import algorithms.RoundRobin;


import model.GanttEntry;


import utils.OutputPrinter;

/**
 *
 * @author nicol
 */
public class Main {
   public static void main(String[] args) {

        Scanner input = new Scanner(System.in);
        ArrayList<Process> processes = new ArrayList<>();
        Random random = new Random();

        int choice;

        do {

            System.out.println("\n=======================================");
            System.out.println("      CPU SCHEDULING SIMULATOR");
            System.out.println("=======================================");
            System.out.println("1. Manual Input");
            System.out.println("2. Random Process Generator");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            choice = input.nextInt();

            switch (choice) {

                case 1:

                    processes.clear();

                    System.out.print("\nEnter number of processes: ");
                    int numberOfProcesses = input.nextInt();

                    for (int i = 1; i <= numberOfProcesses; i++) {

                        System.out.println("\nProcess P" + i);

                        System.out.print("Arrival Time: ");
                        int arrival = input.nextInt();

                        System.out.print("Burst Time: ");
                        int burst = input.nextInt();

                        processes.add(new Process("P" + i, arrival, burst));
                    }

                    displayProcesses(processes);

                    chooseAlgorithm(input, processes);

                    break;

                case 2:

                    processes.clear();

                    System.out.print("\nEnter number of processes: ");
                    numberOfProcesses = input.nextInt();

                    for (int i = 1; i <= numberOfProcesses; i++) {

                        int arrival = random.nextInt(10);
                        int burst = random.nextInt(9) + 1;

                        processes.add(new Process("P" + i, arrival, burst));
                    }

                    System.out.println("\nRandom Processes Generated Successfully!");

                    displayProcesses(processes);

                    chooseAlgorithm(input, processes);

                    break;

                case 0:

                    System.out.println("\nThank you for using the CPU Scheduling Simulator!");

                    break;

                default:

                    System.out.println("\nInvalid choice!");

            }

        } while (choice != 0);

        input.close();

    }

    public static void displayProcesses(ArrayList<Process> processes) {

        System.out.println("\n--------------------------------------");
        System.out.println("Processes");
        System.out.println("--------------------------------------");
        System.out.printf("%-8s %-10s %-10s%n", "PID", "Arrival", "Burst");

        for (Process process : processes) {

            System.out.printf("%-8s %-10d %-10d%n",
                    process.getId(),
                    process.getArrivalTime(),
                    process.getBurstTime());

        }

    }

    public static void chooseAlgorithm(Scanner input, ArrayList<Process> processes) {

        System.out.println("\n=======================================");
        System.out.println("Choose Scheduling Algorithm");
        System.out.println("=======================================");
        System.out.println("1. First Come First Serve (FCFS)");
        System.out.println("2. Shortest Job First (SJF)");
        System.out.println("3. Shortest Remaining Time First (SRTF)");
        System.out.println("4. Round Robin");
        System.out.println("5. Multilevel Feedback Queue (MLFQ)");
        System.out.print("Choice: ");

        int algorithm = input.nextInt();

        switch (algorithm) {

            case 1: {

                 ArrayList<GanttEntry> gantt = FCFS.schedule(processes);
                 OutputPrinter.display(processes, gantt);
                 break;
             }

             case 2: {

                 ArrayList<GanttEntry> gantt = SJF.schedule(processes);
                 OutputPrinter.display(processes, gantt);
                 break;
             }
            case 3:
                ArrayList<GanttEntry> srtfGantt = SRTF.schedule(processes);
                OutputPrinter.display(processes, srtfGantt);
                break;

            case 4:
                int quantum = readPositiveInt(input, "Enter Time Quantum: ");

                ArrayList<GanttEntry> rrGantt =
                        RoundRobin.schedule(processes, quantum);

                OutputPrinter.display(processes, rrGantt);
                break;

            case 5:

                int q0 = readPositiveInt(input, "Enter Q0 Time Quantum: ");

                int q1 = readPositiveInt(input, "Enter Q1 Time Quantum: ");

                int q2 = readPositiveInt(input, "Enter Q2 Time Quantum: ");

                int q3 = readPositiveInt(input, "Enter Q3 Time Quantum: ");

                int allotment = readPositiveInt(input, "Enter Allotment Time: ");

                ArrayList<GanttEntry> mlfqGantt =
                        MLFQ.schedule(processes,
                                q0,
                                q1,
                                q2,      
                                q3,       
                                allotment);

                OutputPrinter.display(processes, mlfqGantt);

                break;
            default:

                System.out.println("Invalid Algorithm!");

        }

    }

    private static int readPositiveInt(Scanner input, String prompt) {

        int value;

        do {

            System.out.print(prompt);
            value = input.nextInt();

            if (value <= 0) {
                System.out.println("Value must be greater than zero.");
            }

        } while (value <= 0);

        return value;
    }
}
