package com.kennel.dogs;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Report 1: dogs available for adoption.
 * The user can filter by breed and size, and export the result to a PDF file.
 */
public class AvailableDogsReportPanel extends JPanel {

    private static final String[] COLUMNS =
            {"ID", "Name", "Breed", "Size", "Gender", "Age", "Weight (kg)", "Arrived"};

    private final DogService dogService = new DogService();
    private final DogReportDAO reportDAO = new DogReportDAO();

    private final JComboBox<DogDAO.Option> breedCombo = new JComboBox<>();
    private final JComboBox<DogDAO.Option> sizeCombo = new JComboBox<>();
    private final JLabel totalLabel = new JLabel("Total: 0 dogs");

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    /** Rows currently shown (the PDF uses the same list). */
    private List<Dog> currentDogs = new ArrayList<>();

    public AvailableDogsReportPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildFilterPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(totalLabel, BorderLayout.SOUTH);

        loadFilters();
        search();
    }

    private JPanel buildFilterPanel() {
        JButton searchButton = new JButton("Search");
        JButton exportButton = new JButton("Export PDF");
        searchButton.addActionListener(e -> search());
        exportButton.addActionListener(e -> exportPdf());

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.add(new JLabel("Breed:"));
        panel.add(breedCombo);
        panel.add(new JLabel("Size:"));
        panel.add(sizeCombo);
        panel.add(searchButton);
        panel.add(exportButton);
        return panel;
    }

    /** Fills the filter combos. The first item "All" has a null code (= no filter). */
    private void loadFilters() {
        try {
            breedCombo.addItem(new DogDAO.Option(null, "All"));
            for (DogDAO.Option option : dogService.breeds()) {
                breedCombo.addItem(option);
            }
            sizeCombo.addItem(new DogDAO.Option(null, "All"));
            for (DogDAO.Option option : dogService.sizes()) {
                sizeCombo.addItem(option);
            }
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void search() {
        try {
            DogDAO.Option breed = (DogDAO.Option) breedCombo.getSelectedItem();
            DogDAO.Option size = (DogDAO.Option) sizeCombo.getSelectedItem();
            currentDogs = reportDAO.findAvailable(
                    breed == null ? null : breed.code(),
                    size == null ? null : size.code());

            tableModel.setRowCount(0);
            for (Dog d : currentDogs) {
                tableModel.addRow(rowOf(d));
            }
            totalLabel.setText("Total: " + currentDogs.size() + " dogs");
        } catch (SQLException e) {
            showError(e);
        }
    }

    private Object[] rowOf(Dog d) {
        return new Object[]{d.getDogId(), d.getName(), d.getBreedName(), d.getSizeName(),
                d.getGender(), d.getAge(), d.getWeight(), d.getDateArrived()};
    }

    // ------------------------------------------------------------ PDF EXPORT

    private void exportPdf() {
        if (currentDogs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There is nothing to export.",
                    "Export PDF", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("available_dogs.pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }

        try (FileOutputStream out = new FileOutputStream(file)) {
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            Paragraph title = new Paragraph("Dogs available for adoption",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16));
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            DogDAO.Option breed = (DogDAO.Option) breedCombo.getSelectedItem();
            DogDAO.Option size = (DogDAO.Option) sizeCombo.getSelectedItem();
            document.add(new Paragraph("Date: " + LocalDate.now()
                    + "     Breed: " + (breed == null ? "All" : breed.label())
                    + "     Size: " + (size == null ? "All" : size.label()),
                    FontFactory.getFont(FontFactory.HELVETICA, 9)));
            document.add(new Paragraph(" "));

            // Table with a bold header row and one row per dog
            PdfPTable pdfTable = new PdfPTable(COLUMNS.length);
            pdfTable.setWidthPercentage(100);
            for (String column : COLUMNS) {
                pdfTable.addCell(new PdfPCell(
                        new Phrase(column, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9))));
            }
            for (Dog d : currentDogs) {
                for (Object value : rowOf(d)) {
                    pdfTable.addCell(new PdfPCell(
                            new Phrase(value == null ? "" : value.toString(),
                                    FontFactory.getFont(FontFactory.HELVETICA, 9))));
                }
            }
            document.add(pdfTable);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Total: " + currentDogs.size() + " dogs",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
            document.close();

            JOptionPane.showMessageDialog(this, "PDF saved:\n" + file.getAbsolutePath(),
                    "Export PDF", JOptionPane.INFORMATION_MESSAGE);
        } catch (DocumentException | IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not create the PDF: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showError(SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
