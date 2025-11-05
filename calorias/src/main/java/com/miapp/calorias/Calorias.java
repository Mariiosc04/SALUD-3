package com.miapp.calorias;

import java.awt.*;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class Calorias extends JFrame {

    private JComboBox<String> comboTipo, comboComida, comboActividad, comboSexo;
    private DefaultComboBoxModel<String> modeloComidas;
    private JLabel labelImagen, labelCalorias, labelObjetivo;
    private JTextField txtPeso, txtAltura, txtEdad, txtTotal;
    private JButton btnAgregar, btnReiniciar, btnCalcular, btnExportar;

    private int totalCalorias = 0;
    private int caloriasSeleccionadas = 0;
    private double caloriasObjetivo = 0;

    
    private List<String[]> registros = new ArrayList<>();

    public Calorias() {
        super("Gestión de Calorías");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 700);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;

        
        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("Peso (kg):"), gbc);
        txtPeso = new JTextField();
        gbc.gridx = 1;
        add(txtPeso, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Altura (cm):"), gbc);
        txtAltura = new JTextField();
        gbc.gridx = 1;
        add(txtAltura, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Edad (años):"), gbc);
        txtEdad = new JTextField();
        gbc.gridx = 1;
        add(txtEdad, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        add(new JLabel("Sexo:"), gbc);
        comboSexo = new JComboBox<>(new String[]{"Hombre", "Mujer"});
        gbc.gridx = 1;
        add(comboSexo, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        add(new JLabel("Actividad:"), gbc);
        comboActividad = new JComboBox<>(new String[]{
                "Sedentario", "Ligero", "Moderado", "Activo", "Muy activo"
        });
        gbc.gridx = 1;
        add(comboActividad, gbc);

        btnCalcular = new JButton("Calcular calorías recomendadas");
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        add(btnCalcular, gbc);

        labelObjetivo = new JLabel("Calorías diarias recomendadas: -- kcal", SwingConstants.CENTER);
        gbc.gridy = 6;
        add(labelObjetivo, gbc);

        
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 7;
        add(new JLabel("Tipo de comida:"), gbc);
        comboTipo = new JComboBox<>(new String[]{"Desayuno", "Almuerzo", "Cena"});
        gbc.gridx = 1;
        add(comboTipo, gbc);

        gbc.gridx = 0; gbc.gridy = 8;
        add(new JLabel("Comida:"), gbc);
        modeloComidas = new DefaultComboBoxModel<>();
        comboComida = new JComboBox<>(modeloComidas);
        gbc.gridx = 1;
        add(comboComida, gbc);

        labelImagen = new JLabel("Selecciona una comida", SwingConstants.CENTER);
        labelImagen.setPreferredSize(new Dimension(300, 200));
        gbc.gridx = 0; gbc.gridy = 9; gbc.gridwidth = 2;
        gbc.weightx = 1; gbc.weighty = 1;
        add(labelImagen, gbc);

        labelCalorias = new JLabel("Calorías: 0 kcal", SwingConstants.CENTER);
        gbc.gridy = 10;
        add(labelCalorias, gbc);

        
        JPanel panelBotones = new JPanel();
        btnAgregar = new JButton("Añadir comida");
        btnReiniciar = new JButton("Reiniciar total");
        btnExportar = new JButton("Exportar a Excel");
        panelBotones.add(btnAgregar);
        panelBotones.add(btnReiniciar);
        panelBotones.add(btnExportar);
        gbc.gridy = 11;
        add(panelBotones, gbc);

        
        gbc.gridwidth = 1;
        gbc.gridy = 12; gbc.gridx = 0;
        add(new JLabel("Total diario:"), gbc);
        txtTotal = new JTextField("0 kcal");
        txtTotal.setEditable(false);
        gbc.gridx = 1;
        add(txtTotal, gbc);

        
        comboTipo.addActionListener(e -> actualizarComidas());
        comboComida.addActionListener(e -> mostrarComida());
        btnAgregar.addActionListener(e -> agregarCalorias());
        btnReiniciar.addActionListener(e -> reiniciarCalorias());
        btnCalcular.addActionListener(e -> calcularObjetivo());
        btnExportar.addActionListener(e -> exportarExcel());

        actualizarComidas();
    }

    private void actualizarComidas() {
        modeloComidas.removeAllElements();
        String tipo = (String) comboTipo.getSelectedItem();
        if (tipo == null) return;

        switch (tipo) {
            case "Desayuno" -> {
                modeloComidas.addElement("Tostadas");
                modeloComidas.addElement("Cereal");
                modeloComidas.addElement("Café con leche");
            }
            case "Almuerzo" -> {
                modeloComidas.addElement("Pollo con arroz");
                modeloComidas.addElement("Ensalada");
                modeloComidas.addElement("Pasta");
            }
            case "Cena" -> {
                modeloComidas.addElement("Sopa");
                modeloComidas.addElement("Pescado");
                modeloComidas.addElement("Fruta");
            }
        }
        comboComida.setSelectedIndex(0);
    }

    private void mostrarComida() {
        String comida = (String) comboComida.getSelectedItem();
        if (comida == null) return;

        caloriasSeleccionadas = switch (comida) {
            case "Tostadas" -> 150;
            case "Cereal" -> 200;
            case "Café con leche" -> 100;
            case "Pollo con arroz" -> 400;
            case "Ensalada" -> 180;
            case "Pasta" -> 350;
            case "Sopa" -> 150;
            case "Pescado" -> 250;
            case "Fruta" -> 90;
            default -> 0;
        };

        labelCalorias.setText("Calorías: " + caloriasSeleccionadas + " kcal");

       
        try {
            Image img = cargarImagenRecurso(comida.toLowerCase().replace(" ", "_") + ".png");
            if (img != null) {
                Image scaled = img.getScaledInstance(300, 200, Image.SCALE_SMOOTH);
                labelImagen.setIcon(new ImageIcon(scaled));
                labelImagen.setText("");
            } else {
                labelImagen.setIcon(null);
                labelImagen.setText("No se encontró la imagen");
            }
        } catch (IOException ex) {
            labelImagen.setIcon(null);
            labelImagen.setText("Error al cargar la imagen");
        }
    }

    private void agregarCalorias() {
        totalCalorias += caloriasSeleccionadas;
        txtTotal.setText(totalCalorias + " kcal");

        String tipo = (String) comboTipo.getSelectedItem();
        String comida = (String) comboComida.getSelectedItem();

        
        java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String fecha = java.time.LocalDateTime.now().format(dtf);
        registros.add(new String[]{
                fecha,
                tipo,
                comida,
                String.valueOf(caloriasSeleccionadas),
                String.valueOf((int) caloriasObjetivo)
        });

        if (caloriasObjetivo > 0 && totalCalorias > caloriasObjetivo) {
            JOptionPane.showMessageDialog(this,
                    "Has superado tus calorías diarias recomendadas (" + (int) caloriasObjetivo + " kcal).",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void reiniciarCalorias() {
        totalCalorias = 0;
        txtTotal.setText("0 kcal");
        labelCalorias.setText("Calorías: 0 kcal");
        registros.clear(); 
    }

  private void exportarExcel() {
    try {
        if (registros.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No hay datos para exportar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        
        Excel.exportToExcel(registros);

        JOptionPane.showMessageDialog(this,
                "Los datos se han exportado correctamente.\n" +
                "Se generaron el Excel, los gráficos y el PDF.",
                "Exportación exitosa", JOptionPane.INFORMATION_MESSAGE);

        registros.clear();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
                "Error al exportar: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}





    private void calcularObjetivo() {
        try {
            double peso = Double.parseDouble(txtPeso.getText());
            double altura = Double.parseDouble(txtAltura.getText());
            int edad = Integer.parseInt(txtEdad.getText());
            String sexo = (String) comboSexo.getSelectedItem();
            String actividad = (String) comboActividad.getSelectedItem();

            double tmb;
            if (sexo.equals("Hombre")) {
                tmb = 88.36 + (13.4 * peso) + (4.8 * altura) - (5.7 * edad);
            } else {
                tmb = 447.6 + (9.2 * peso) + (3.1 * altura) - (4.3 * edad);
            }

            double factor = switch (actividad) {
                case "Sedentario" -> 1.2;
                case "Ligero" -> 1.375;
                case "Moderado" -> 1.55;
                case "Activo" -> 1.725;
                case "Muy activo" -> 1.9;
                default -> 1.2;
            };

            caloriasObjetivo = tmb * factor;
            labelObjetivo.setText("Calorías diarias recomendadas: " + (int) caloriasObjetivo + " kcal");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Introduce valores válidos en peso, altura y edad.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Image cargarImagenRecurso(String nombre) throws IOException {
        URL recurso = getClass().getResource("/imagenes/" + nombre);
        if (recurso == null) {
            return null;
        }
        return ImageIO.read(recurso);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calorias().setVisible(true));
    }
}
