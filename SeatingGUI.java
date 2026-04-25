import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.util.List;

// -------------------- Student Class --------------------
class Student {
    private String roll;
    private String name;
    private List<String> subjects;

    public Student(String roll, String name, List<String> subjects) {
        this.roll = roll;
        this.name = name;
        this.subjects = new ArrayList<>(subjects);
    }

    public String getRoll() { return roll; }
    public String getName() { return name; }
    public List<String> getSubjects() { return subjects; }
}

// -------------------- Room Class --------------------
class Room {
    private String roomId;
    private int capacity;

    public Room(String roomId, int capacity) {
        this.roomId = roomId;
        this.capacity = capacity;
    }

    public String getRoomId() { return roomId; }
    public int getCapacity() { return capacity; }
}

// -------------------- Seat Assignment --------------------
class SeatAssignment {
    private Student student;
    private String roomId;
    private int seatNo;

    public SeatAssignment(Student s, String roomId, int seatNo) {
        this.student = s;
        this.roomId = roomId;
        this.seatNo = seatNo;
    }

    public Student getStudent() { return student; }
    public String getRoomId() { return roomId; }
    public int getSeatNo() { return seatNo; }

    public String toCSV() {
        return student.getRoll() + "," + student.getName() + "," + roomId + "," + seatNo;
    }
}

// -------------------- Scheduler Interface --------------------
interface Scheduler {
    List<SeatAssignment> generate(List<Student> students, List<Room> rooms);
}

// -------------------- Simple Scheduler --------------------
class SimpleScheduler implements Scheduler {
    @Override
    public List<SeatAssignment> generate(List<Student> students, List<Room> rooms) {
        List<SeatAssignment> list = new ArrayList<>();
        int i = 0;

        for (Room r : rooms) {
            for (int seat = 1; seat <= r.getCapacity() && i < students.size(); seat++) {
                list.add(new SeatAssignment(students.get(i), r.getRoomId(), seat));
                i++;
            }
        }

        return list;
    }
}

// -------------------- MAIN GUI CLASS --------------------
public class SeatingGUI extends JFrame implements ActionListener {

    private JButton uploadBtn, addRoomBtn, generateBtn, exportBtn, clearBtn, exitBtn;
    private JTextArea resultArea;
    private List<Student> students = new ArrayList<>();
    private List<Room> rooms = new ArrayList<>();
    private JFileChooser fileChooser = new JFileChooser();
    private Scheduler scheduler = new SimpleScheduler();

    public SeatingGUI() {

        setTitle("Examination Seating Arrangement System");
        setSize(780, 560);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(240, 248, 255));

        JLabel title = new JLabel("Examination Seating Arrangement System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBounds(150, 10, 500, 30);
        add(title);

        uploadBtn = new JButton("Upload CSV");
        uploadBtn.setBounds(30, 60, 120, 32);
        uploadBtn.addActionListener(this);
        add(uploadBtn);

        addRoomBtn = new JButton("Add Room");
        addRoomBtn.setBounds(170, 60, 120, 32);
        addRoomBtn.addActionListener(this);
        add(addRoomBtn);

        generateBtn = new JButton("Generate Seating");
        generateBtn.setBounds(310, 60, 160, 32);
        generateBtn.addActionListener(this);
        add(generateBtn);

        exportBtn = new JButton("Export CSV");
        exportBtn.setBounds(490, 60, 120, 32);
        exportBtn.addActionListener(this);
        add(exportBtn);

        clearBtn = new JButton("Clear");
        clearBtn.setBounds(630, 60, 100, 32);
        clearBtn.addActionListener(this);
        add(clearBtn);

        exitBtn = new JButton("Exit");
        exitBtn.setBounds(630, 100, 100, 32);
        exitBtn.addActionListener(this);
        add(exitBtn);

        resultArea = new JTextArea();
        resultArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        resultArea.setEditable(false);

        JScrollPane scroll = new JScrollPane(resultArea);
        scroll.setBounds(30, 150, 700, 350);
        add(scroll);

        rooms.add(new Room("H101", 30));
        rooms.add(new Room("H102", 30));
        rooms.add(new Room("H201", 40));
    }

    // -------------------- CSV Loader --------------------
    private void loadCSV(File f) throws Exception {
        students.clear();
        BufferedReader br = new BufferedReader(new FileReader(f));
        String line;
        int count = 0;

        while ((line = br.readLine()) != null) {
            if (count == 0) { count++; continue; }  // Skip header

            String[] p = line.split(",");
            if (p.length < 2) continue;

            String roll = p[0].trim();
            String name = p[1].trim();

            List<String> subs = new ArrayList<>();
            if (p.length >= 3) subs = Arrays.asList(p[2].split("\\|"));

            students.add(new Student(roll, name, subs));
        }
        br.close();
    }

    // -------------------- Export to CSV --------------------
    private void exportCSV(List<SeatAssignment> list, File out) throws Exception {
        BufferedWriter bw = new BufferedWriter(new FileWriter(out));
        bw.write("Roll,Name,Room,Seat\n");

        for (SeatAssignment sa : list)
            bw.write(sa.toCSV() + "\n");

        bw.close();
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == uploadBtn) {

            fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
            int res = fileChooser.showOpenDialog(this);

            if (res == JFileChooser.APPROVE_OPTION) {
                try {
                    loadCSV(fileChooser.getSelectedFile());
                    JOptionPane.showMessageDialog(this, "Loaded " + students.size() + " students.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            }
        }

        else if (e.getSource() == addRoomBtn) {

            JTextField rField = new JTextField();
            JTextField cField = new JTextField();

            Object[] msg = {"Room ID:", rField, "Capacity:", cField};

            int opt = JOptionPane.showConfirmDialog(this, msg, "Add Room", JOptionPane.OK_CANCEL_OPTION);

            if (opt == JOptionPane.OK_OPTION) {
                try {
                    rooms.add(new Room(rField.getText().trim(), Integer.parseInt(cField.getText().trim())));
                    JOptionPane.showMessageDialog(this, "Room Added!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Invalid Input.");
                }
            }
        }

        else if (e.getSource() == generateBtn) {

            if (students.isEmpty()) {

                // ---------- RANDOMIZER SECTION ----------
                List<String> first = Arrays.asList(
                        "Aarav","Vivaan","Advik","Arjun","Reyansh","Sai","Karthik",
                        "Manoj","Vamsi","Rohit","Ananya","Meera","Saanvi","Ishita",
                        "Riya","Shruti","Harshini","Keerthi","Simran","Nisha"
                );

                List<String> last = Arrays.asList(
                        "Reddy","Sharma","Verma","Gupta","Khan","Shetty","Goud","Yadav","Patel","Nair"
                );

                List<String> subs = Arrays.asList(
                        "CS","MA","EC","DS","AI","ML","Python","Java"
                );

                Random r = new Random();
                students.clear();

                for (int i = 1; i <= 200; i++) {
                    String roll = String.format("24R11A67%02d", i);
                    String name = first.get(r.nextInt(first.size())) + " " +
                                  last.get(r.nextInt(last.size()));

                    Collections.shuffle(subs);
                    students.add(new Student(roll, name, subs.subList(0, 2)));
                }

                JOptionPane.showMessageDialog(this, "Generated 200 sample students.");
            }

            List<SeatAssignment> out = scheduler.generate(students, rooms);

            StringBuilder sb = new StringBuilder();
            sb.append("Total Students: ").append(students.size()).append("\n");
            sb.append("Total Rooms: ").append(rooms.size()).append("\n\n");

            Map<String, List<SeatAssignment>> map = new LinkedHashMap<>();
            for (SeatAssignment s : out)
                map.computeIfAbsent(s.getRoomId(), k -> new ArrayList<>()).add(s);

            for (Room r : rooms) {
                sb.append("Hall: ").append(r.getRoomId())
                  .append(" (Capacity: ").append(r.getCapacity()).append(")\n");

                List<SeatAssignment> lst = map.getOrDefault(r.getRoomId(), new ArrayList<>());
                for (SeatAssignment s : lst)
                    sb.append("  ").append(s.getSeatNo()).append(". ")
                      .append(s.getStudent().getRoll())
                      .append(" - ").append(s.getStudent().getName()).append("\n");

                sb.append("\n");
            }

            resultArea.setText(sb.toString());
        }

        else if (e.getSource() == exportBtn) {

            if (students.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nothing to export!");
                return;
            }

            int res = fileChooser.showSaveDialog(this);
            if (res == JFileChooser.APPROVE_OPTION) {

                File out = fileChooser.getSelectedFile();
                if (!out.getName().endsWith(".csv"))
                    out = new File(out.getAbsolutePath() + ".csv");

                try {
                    exportCSV(scheduler.generate(students, rooms), out);
                    JOptionPane.showMessageDialog(this, "Exported Successfully!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            }
        }

        else if (e.getSource() == clearBtn) {
            students.clear();
            resultArea.setText("");
        }

        else if (e.getSource() == exitBtn) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        new SeatingGUI();
    }
}


