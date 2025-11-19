/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.trainticketbooking;

/**
 *
 * @author Asus
 */


import javax.swing.*;
import java.awt.event.ActionEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

public class Trainticketbook {
    private static final int[][] Distances = {
            {0, 10, 22, -1, 8, -1},
            {10, 0, 15, 9, -1, 7},
            {22, 15, 0, 9, -1, -1},
            {-1, 9, 9, 0, 5, 12},
            {8, -1, -1, 5, 0, 16},
            {-1, 7, -1, 12, 16, 0}
    };
    private static final int Trainspeed = 30; // km/h
    private static final DateTimeFormatter Timeformatter = DateTimeFormatter.ofPattern("HH:mm");

    
    private static final String[] Timeformat = {"A", "B", "C", "D", "E", "F"};
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> FrameDisplay());
    }

    private static void FrameDisplay() {
        JFrame frame = new JFrame("Metro Train Ticket Booking System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(450, 300);

        JPanel panel = new JPanel();
        frame.add(panel);
        Components(panel);

        frame.setVisible(true);
    }

    private static void Components(JPanel panel) {
        panel.setLayout(null);

        JLabel startLabel = new JLabel("Start Station:");
        startLabel.setBounds(10, 20, 120, 25);
        panel.add(startLabel);

        JComboBox<String> start = new JComboBox<>(Timeformat);
        start.setBounds(150, 20, 100, 25);
        panel.add(start);

        JLabel destinationLabel = new JLabel("Destination Station:");
        destinationLabel.setBounds(10, 60, 120, 25);
        panel.add(destinationLabel);

        JComboBox<String> destination = new JComboBox<>(Timeformat);
        destination.setBounds(150, 60, 100, 25);
        panel.add(destination);

        JLabel timeLabel = new JLabel("Start Time:");
        timeLabel.setBounds(10, 100, 120, 25);
        panel.add(timeLabel);

        JComboBox<String> timebox = new JComboBox<>();
        for (int  hour = 6; hour <= 20; hour++) {
            timebox.addItem(String.format("%02d:00", hour));
        }
        timebox.setBounds(150, 100, 100, 25);
        panel.add(timebox);

        JButton EnterButton = new JButton("Enter");
        EnterButton.setBounds(250, 160, 80, 25);
        panel.add(EnterButton);

        EnterButton.addActionListener((ActionEvent e) -> {
            String startStation = (String) start.getSelectedItem();
            String destinationStation = (String) destination.getSelectedItem();
            String intendedStartTime = (String) timebox.getSelectedItem();
            
            String result = TripDetails(startStation, destinationStation, intendedStartTime);
            showOutputFrame(result);
        });
    }

    private static String TripDetails(String start, String destination, String startTime) {
        int startIndex = getIndex(start);
        int destinationIndex = getIndex(destination);

        if (startIndex == -1 || destinationIndex == -1 || startIndex == destinationIndex) {
            return "Enter valid stations.";
        }

        List<Integer> path = findingShortestPath(startIndex, destinationIndex);
        if (path.isEmpty()) {
            return "There is no path between " + start + " and " + destination;
        }

        LocalTime intendedStart = LocalTime.parse(startTime, Timeformatter);
        StringBuilder tripDetails = new StringBuilder();
        tripDetails.append("Trip ").append(start).append(" to ").append(destination).append("\n")
                .append("--------------\n");

        int totalTravelTime = 0;
        LocalTime PresentStartTime = intendedStart;

        for (int i = 0; i < path.size() - 1; i++) {
            int PresentStation = path.get(i);
            int nextStation = path.get(i + 1);

            int PartialDistance = Distances[PresentStation][nextStation];
            int PartialTravelTime = (PartialDistance * 60) / Trainspeed;
            totalTravelTime += PartialTravelTime;
            LocalTime segmentEndTime = PresentStartTime.plusMinutes(PartialTravelTime);

            tripDetails.append(Timeformat[PresentStation]).append(" to ").append(Timeformat[nextStation])
                    .append(" : Start at ").append(PresentStartTime.format(Timeformatter))
                    .append(" - Stops at ").append(segmentEndTime.format(Timeformatter)).append("\n");

            PresentStartTime = segmentEndTime.plusMinutes(8); // Adding buffer time of 8 minutes
            totalTravelTime += 8; // Add buffer time
        }

        tripDetails.append("Total time = ").append(totalTravelTime).append(" minutes");
        return tripDetails.toString();
    }

    private static void showOutputFrame(String result) {
        JFrame resultFrame = new JFrame("Trip Details");
        resultFrame.setSize(400, 300);
        JTextArea resultArea = new JTextArea(result);
        resultArea.setEditable(false);
        resultFrame.add(new JScrollPane(resultArea));
        resultFrame.setVisible(true);
    }

    private static int getIndex(String station) {
        for (int i = 0; i < Timeformat.length; i++) {
            if (Timeformat[i].equals(station)) {
                return i;
            }
        }
        return -1;
    }

    private static List<Integer> findingShortestPath(int start, int end) {
        int[] distances = new int[Timeformat.length];
        int[] previous = new int[Timeformat.length];
        boolean[] visited = new boolean[Timeformat.length];
        
        for (int i = 0; i < Timeformat.length; i++) {
            distances[i] = Integer.MAX_VALUE;
            previous[i] = -1;
        }
        distances[start] = 0;

        PriorityQueue<Node> pq = new PriorityQueue<>((a, b) -> a.distance - b.distance);
        pq.add(new Node(start, 0));

        while (!pq.isEmpty()) {
            Node current = pq.poll();
            int nodeIndex = current.index;

            if (visited[nodeIndex]) continue;
            visited[nodeIndex] = true;

            for (int i = 0; i < Timeformat.length; i++) {
                int distance = Distances[nodeIndex][i];
                if (distance != -1 && !visited[i]) {
                    int newDist = distances[nodeIndex] + distance;
                    if (newDist < distances[i]) {
                        distances[i] = newDist;
                        previous[i] = nodeIndex;
                        pq.add(new Node(i, newDist));
                    }
                }
            }
        }

        List<Integer> path = new ArrayList<>();
        for (int at = end; at != -1; at = previous[at]) {
            path.add(0, at);
        }
        return path.get(0) == start ? path : new ArrayList<>();
    }

    static class Node {
        int index, distance;

        Node(int index, int distance) {
            this.index = index;
            this.distance = distance;
        }
    }
}
