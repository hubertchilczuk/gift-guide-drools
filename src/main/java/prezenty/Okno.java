package prezenty;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

public class Okno extends JFrame implements Komunikacja {

    private static final long serialVersionUID = 1L;

    private final JLabel lblPytanie = new JLabel();
    private final JPanel panelOdpowiedzi = new JPanel();
    private final JTextArea historia = new JTextArea();
    private final JButton btnDalej = new JButton("Dalej");
    private final JButton btnOdNowa = new JButton("Od nowa");
    private final JButton btnZakoncz = new JButton("Zakończ");

    private final BlockingQueue<Object> kolejka = new LinkedBlockingQueue<>();

    private final List<AbstractButton> przyciski = new ArrayList<>();
    private JSpinner spinner;
    private final List<String> wyniki = new ArrayList<>();

    public Okno() {
        super("System ekspercki - Drools");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);

        lblPytanie.setFont(lblPytanie.getFont().deriveFont(Font.BOLD, 16f));
        lblPytanie.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));

        panelOdpowiedzi.setLayout(new BoxLayout(panelOdpowiedzi, BoxLayout.Y_AXIS));
        panelOdpowiedzi.setBorder(BorderFactory.createEmptyBorder(5, 25, 5, 15));

        historia.setEditable(false);
        historia.setLineWrap(true);
        historia.setWrapStyleWord(true);
        JScrollPane scrollHistoria = new JScrollPane(historia);
        scrollHistoria.setPreferredSize(new Dimension(280, 0));
        scrollHistoria.setBorder(BorderFactory.createTitledBorder("Twoje odpowiedzi"));

        JPanel dol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        dol.add(btnOdNowa);
        dol.add(btnZakoncz);
        dol.add(btnDalej);
        btnOdNowa.setVisible(false);
        btnZakoncz.setVisible(false);

        JPanel srodek = new JPanel(new BorderLayout());
        srodek.add(lblPytanie, BorderLayout.NORTH);
        JScrollPane scrollOdpowiedzi = new JScrollPane(panelOdpowiedzi);
        scrollOdpowiedzi.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        srodek.add(scrollOdpowiedzi, BorderLayout.CENTER);

        add(srodek, BorderLayout.CENTER);
        add(scrollHistoria, BorderLayout.EAST);
        add(dol, BorderLayout.SOUTH);

        btnDalej.addActionListener(e -> kliknietoDalej());
        btnOdNowa.addActionListener(e -> kolejka.add(Boolean.TRUE));
        btnZakoncz.addActionListener(e -> kolejka.add(Boolean.FALSE));
    }

    @Override
    public String pytanieJednokrotne(String tresc, List<String> odpowiedzi) {
        pokazOpcje(tresc, odpowiedzi, false);
        @SuppressWarnings("unchecked")
        List<String> wybrane = (List<String>) czekaj();
        dopiszDoHistorii(tresc, wybrane.get(0));
        return wybrane.get(0);
    }

    @Override
    public List<String> pytanieWielokrotne(String tresc, List<String> odpowiedzi) {
        pokazOpcje(tresc, odpowiedzi, true);
        @SuppressWarnings("unchecked")
        List<String> wybrane = (List<String>) czekaj();
        dopiszDoHistorii(tresc, String.join(", ", wybrane));
        return wybrane;
    }

    @Override
    public int pytanieLiczbowe(String tresc) {
        SwingUtilities.invokeLater(() -> {
            wyczyscPanel();
            lblPytanie.setText(html(tresc));
            spinner = new JSpinner(new SpinnerNumberModel(0, 0, 1000, 1));
            spinner.setMaximumSize(new Dimension(120, 30));
            spinner.setAlignmentX(LEFT_ALIGNMENT);
            panelOdpowiedzi.add(spinner);
            odswiez();
        });
        int liczba = (Integer) czekaj();
        dopiszDoHistorii(tresc, String.valueOf(liczba));
        return liczba;
    }

    @Override
    public void pokazPrezent(String nazwa, String uzasadnienie) {
        wyniki.add("<b>" + nazwa + "</b><br>" + uzasadnienie);
    }

    public void nowaSesja() {
        wyniki.clear();
        SwingUtilities.invokeLater(() -> {
            historia.setText("");
            btnDalej.setVisible(true);
            btnOdNowa.setVisible(false);
            btnZakoncz.setVisible(false);
            setVisible(true);
        });
    }

    public boolean koniec() {
        StringBuilder sb = new StringBuilder();
        for (String w : wyniki) {
            sb.append(w).append("<br><br>");
        }
        SwingUtilities.invokeLater(() -> {
            wyczyscPanel();
            lblPytanie.setText(html("Koniec wnioskowania. Wynik:"));
            JLabel lblWynik = new JLabel(html(sb.toString()));
            lblWynik.setFont(lblWynik.getFont().deriveFont(15f));
            panelOdpowiedzi.add(lblWynik);
            btnDalej.setVisible(false);
            btnOdNowa.setVisible(true);
            btnZakoncz.setVisible(true);
            odswiez();
        });
        return (Boolean) czekaj();
    }

    private void pokazOpcje(String tresc, List<String> odpowiedzi, boolean wielokrotny) {
        SwingUtilities.invokeLater(() -> {
            wyczyscPanel();
            lblPytanie.setText(html(tresc));
            ButtonGroup grupa = new ButtonGroup();
            for (String odp : odpowiedzi) {
                AbstractButton b;
                if (wielokrotny) {
                    b = new JCheckBox(html(odp));
                } else {
                    b = new JRadioButton(html(odp));
                    grupa.add(b);
                }
                b.setActionCommand(odp);
                b.setFont(b.getFont().deriveFont(14f));
                b.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
                przyciski.add(b);
                panelOdpowiedzi.add(b);
            }
            odswiez();
        });
    }

    private void kliknietoDalej() {
        if (spinner != null) {
            try {
                spinner.commitEdit();
            } catch (java.text.ParseException ex) {
                JOptionPane.showMessageDialog(this, "Podaj poprawną liczbę.");
                return;
            }
            btnDalej.setEnabled(false);
            kolejka.add(spinner.getValue());
            return;
        }
        List<String> wybrane = new ArrayList<>();
        for (AbstractButton b : przyciski) {
            if (b.isSelected()) {
                wybrane.add(b.getActionCommand());
            }
        }
        if (wybrane.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Wybierz przynajmniej jedną odpowiedź.");
            return;
        }
        btnDalej.setEnabled(false);
        kolejka.add(wybrane);
    }

    private Object czekaj() {
        try {
            return kolejka.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    private void dopiszDoHistorii(String pytanie, String odpowiedz) {
        SwingUtilities.invokeLater(() -> historia.append("- " + pytanie + "\n   -> " + odpowiedz + "\n\n"));
    }

    private void wyczyscPanel() {
        panelOdpowiedzi.removeAll();
        przyciski.clear();
        spinner = null;
    }

    private void odswiez() {
        btnDalej.setEnabled(true);
        panelOdpowiedzi.revalidate();
        panelOdpowiedzi.repaint();
    }

    private static String html(String tekst) {
        return "<html><div style='width:430px'>" + tekst + "</div></html>";
    }
}
