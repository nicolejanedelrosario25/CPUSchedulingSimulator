/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author nicol
 */
public class GanttEntry {

    private String processId;
    private int startTime;
    private int endTime;
    private String queue;

    public GanttEntry(String processId, int startTime, int endTime, String queue) {
        this.processId = processId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.queue = queue;
    }

    public String getProcessId() {
        return processId;
    }

    public int getStartTime() {
        return startTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public String getQueue() {
        return queue;
    }

}