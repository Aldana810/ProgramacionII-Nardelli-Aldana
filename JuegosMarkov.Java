import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.util.List;

class Main {

    enum Clima {
        CALMA("Calma", 3.2), BRISA("Brisa", 5.2), RAFAGA("Rafaga", 7.8);
        final String desc; final double vel;
        Clima(String d, double v) { desc = d; vel = v; }
    }

    static class MarkovClima {
        private static final Clima[] E = Clima.values();
        private final double[][] m = {{0.55, 0.35, 0.10}, {0.30, 0.45, 0.25}, {0.20, 0.50, 0.30}};
        Clima actual = Clima.CALMA;
        private final Random r = new Random();
        Clima siguiente() {
            int f = actual.ordinal(); double p = r.nextDouble(), a = 0;
            for (int c = 0; c < E.length; c++) { a += m[f][c]; if (p <= a) { actual = E[c]; return actual; } }
            return actual = E[E.length - 1];
        }
    }

    static class NodoPiso {
        final String nom; final int pts; final Color pared, vent;
        final List<NodoPiso> hijos = new ArrayList<>();
        NodoPiso(String n, int p, Color pa, Color ve) { nom = n; pts = p; pared = pa; vent = ve; }
        void add(NodoPiso h) { hijos.add(h); }
    }

    static class Bloque {
        final int niv; final double x, an, al; final NodoPiso tipo; final Bloque soporte;
        boolean conectadoCimientos;
        Bloque(int n, double x, double a, double h, NodoPiso t, Bloque s) {
            niv = n; this.x = x; an = a; al = h; tipo = t; soporte = s;
            conectadoCimientos = (n == 0) || (s != null && s.conectadoCimientos);
        }
    }

    static class Persona {
        double x, vel, paso;
        int dir, pisoAsignado;
        double offsetRelativo;
        Color col;
        Persona(double x, double v, int d, Color c) { this.x = x; vel = v; dir = d; col = c; }
    }

    static class Pajaro {
        double x, yRelativaHueco, vx, ala;
        Pajaro(double x, double yRelativaHueco, double vx, double a) {
            this.x = x; this.yRelativaHueco = yRelativaHueco; this.vx = vx; ala = a;
        }
    }

    static class LineaViento {
        double x, y, largo, vel;
        LineaViento(double x, double y, double l, double v) { this.x = x; this.y = y; largo = l; vel = v; }
    }

    static class RegistroPuntaje {
        final String nombre;
        final int puntos;
        RegistroPuntaje(String nombre, int puntos) {
            this.nombre = nombre;
            this.puntos = puntos;
        }
    }

    static class VentanaJuego extends JFrame {
        private static final int PISOS_META = 8;
        private static final String ARCHIVO_RECORDS = "records.txt";
        private final List<Bloque> torre = new ArrayList<>();
        private final MarkovClima markov = new MarkovClima();
        private final List<Persona> personas = new ArrayList<>();
        private final List<Pajaro> pajaros = new ArrayList<>();
        private final List<LineaViento> viento = new ArrayList<>();
        private final List<RegistroPuntaje> ranking = new ArrayList<>();
        private final int[][] estrellas = new int[35][2];
        private final Random rnd = new Random();
        private NodoPiso raiz, actualTipo;
        private String nombreJugador = "Jugador";
        private double gruaX = 180, ancho = 180, alto = 36, sueloY = 470;
        private int dirGrua = 1, pts = 0, ticksAvisoClima = 0;
        private boolean gameOver = false, victoria = false;
        private String avisoClima = "", msg = "Meta: 8 pisos | Espera que pasen los pajaros y suelta";
        private final JLabel lbl1 = new JLabel(), lbl2 = new JLabel();
        private final JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));

        VentanaJuego() {
            setTitle("Torre Markov + Arbol + Grafo");
            setSize(820, 620);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout());

            cargarRecords();

            Color[] cols = {Color.RED, Color.YELLOW, Color.GREEN, Color.MAGENTA, Color.ORANGE};
            for (int i = 0; i < 6; i++) personas.add(new Persona(80 + i * 115, 0.7 + rnd.nextDouble() * 0.6, i % 2 == 0 ? 1 : -1, cols[i % 5]));
            for (int i = 0; i < 3; i++) {
                double yRel = 0.25 + i * 0.25;
                pajaros.add(new Pajaro(-40 - i * 240, yRel, 1.8 + rnd.nextDouble() * 1.1, i * 1.4));
            }
            for (int i = 0; i < 14; i++) viento.add(new LineaViento(rnd.nextInt(820), 60 + rnd.nextInt(320), 25 + rnd.nextInt(45), 4 + rnd.nextDouble() * 5));
            for (int i = 0; i < estrellas.length; i++) { estrellas[i][0] = rnd.nextInt(820); estrellas[i][1] = 20 + rnd.nextInt(260); }

            raiz = new NodoPiso("Cimiento", 10, Color.GRAY, Color.WHITE);
            NodoPiso r1 = new NodoPiso("Residencial", 20, new Color(52, 152, 219), new Color(255, 243, 176));
            r1.add(new NodoPiso("Penthouse", 40, new Color(155, 89, 182), new Color(255, 234, 167)));
            NodoPiso r2 = new NodoPiso("Cristal", 25, new Color(26, 188, 156), new Color(214, 245, 245));
            r2.add(new NodoPiso("Mirador", 50, new Color(230, 126, 34), Color.WHITE));
            raiz.add(r1); raiz.add(r2);

            pedirNombre("Ingresa tu nombre antes de empezar:");
            reiniciar();

            JPanel top = new JPanel(new GridLayout(2, 1));
            top.setBackground(new Color(25, 32, 40));
            lbl1.setForeground(Color.WHITE); lbl2.setForeground(new Color(129, 236, 236));
            top.add(lbl1); top.add(lbl2);
            add(top, BorderLayout.NORTH);

            CanvasJuego canvas = new CanvasJuego();
            add(canvas, BorderLayout.CENTER);

            JPanel bot = new JPanel(new BorderLayout());
            bot.setBackground(new Color(45, 52, 54));
            pnlBotones.setOpaque(false);

            JPanel pnlDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            pnlDerecha.setOpaque(false);

            JButton btnRecords = new JButton("Ranking");
            btnRecords.setFocusable(false);
            btnRecords.addActionListener(e -> { mostrarTablaRanking(); canvas.requestFocusInWindow(); });

            JButton btnRe = new JButton("Reiniciar");
            btnRe.setFocusable(false);
            btnRe.addActionListener(e -> {
                pedirNombre("Nombre para la nueva partida:");
                reiniciar();
                canvas.requestFocusInWindow();
            });

            pnlDerecha.add(btnRecords);
            pnlDerecha.add(btnRe);

            bot.add(pnlBotones, BorderLayout.CENTER);
            bot.add(pnlDerecha, BorderLayout.EAST);
            add(bot, BorderLayout.SOUTH);

            canvas.setFocusable(true);
            canvas.addKeyListener(new KeyAdapter() { public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_SPACE) soltar(); } });
            canvas.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { canvas.requestFocusInWindow(); soltar(); } });

            new javax.swing.Timer(20, e -> {
                if (ticksAvisoClima > 0) ticksAvisoClima--;
                if (!gameOver && !victoria) {
                    gruaX += dirGrua * markov.actual.vel;
                    if (gruaX <= 120) { gruaX = 120; dirGrua = 1; }
                    else if (gruaX + ancho >= getWidth() - 150) { gruaX = getWidth() - 150 - ancho; dirGrua = -1; }
                }
                double fc = (markov.actual == Clima.RAFAGA) ? 2.1 : (markov.actual == Clima.BRISA ? 1.35 : 0.85);
                for (Persona p : personas) {
                    if (victoria) {
                        p.paso += 0.24;
                    } else {
                        p.x += p.dir * p.vel; p.paso += 0.18;
                        if (p.x < 30) { p.x = 30; p.dir = 1; } else if (p.x > getWidth() - 30) { p.x = getWidth() - 30; p.dir = -1; }
                    }
                }
                if (!victoria) {
                    for (int i = 0; i < pajaros.size(); i++) {
                        Pajaro pj = pajaros.get(i);
                        pj.x += pj.vx * fc;
                        pj.ala += 0.25 * fc;
                        if (pj.x > getWidth() + 35) {
                            pj.x = -35 - rnd.nextInt(140);
                            pj.yRelativaHueco = 0.2 + rnd.nextDouble() * 0.6;
                            pj.vx = 1.7 + rnd.nextDouble() * 1.2;
                        }
                    }
                }
                for (LineaViento lv : viento) {
                    lv.x += lv.vel * (markov.actual == Clima.RAFAGA ? 2.2 : 1.1);
                    if (lv.x - lv.largo > getWidth() + 20) { lv.x = -20; lv.y = 55 + rnd.nextInt(320); }
                }
                canvas.repaint();
            }).start();
        }

        private void pedirNombre(String mensaje) {
            String entrada = JOptionPane.showInputDialog(this, mensaje, nombreJugador);
            if (entrada != null && !entrada.trim().isEmpty()) {
                nombreJugador = entrada.trim().replace(";", "");
            }
        }

        private void cargarRecords() {
            ranking.clear();
            File f = new File(ARCHIVO_RECORDS);
            if (!f.exists()) return;
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    String[] partes = linea.split(";");
                    if (partes.length == 2) {
                        ranking.add(new RegistroPuntaje(partes[0], Integer.parseInt(partes[1])));
                    }
                }
                ordenarRanking();
            } catch (Exception ignored) {}
        }

        private void guardarRecord(String nombre, int puntos) {
            ranking.add(new RegistroPuntaje(nombre, puntos));
            ordenarRanking();
            try (PrintWriter pw = new PrintWriter(new FileWriter(ARCHIVO_RECORDS))) {
                for (RegistroPuntaje r : ranking) {
                    pw.println(r.nombre + ";" + r.puntos);
                }
            } catch (IOException ignored) {}
        }

        private void ordenarRanking() {
            ranking.sort((a, b) -> Integer.compare(b.puntos, a.puntos));
        }

        private void mostrarTablaRanking() {
            if (ranking.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Aun no hay victorias registradas.\n¡Se el primero en completar los 8 pisos!", "Ranking de Victorias", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            StringBuilder sb = new StringBuilder("TOP PUNTAJES (VICTORIAS):\n\n");
            int limite = Math.min(10, ranking.size());
            for (int i = 0; i < limite; i++) {
                RegistroPuntaje r = ranking.get(i);
                sb.append((i + 1)).append(". ").append(r.nombre).append(" - ").append(r.puntos).append(" pts\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Ranking de Victorias", JOptionPane.INFORMATION_MESSAGE);
        }

        private int obtenerDesplazamientoY() {
            int n = torre.size();
            return Math.max(0, (n - 7) * (int) alto);
        }

        private int obtenerYBloqueColgando(int desp) {
            int n = torre.size();
            return Math.max(80, (int) (sueloY - (n + 2) * alto + desp));
        }

        private int obtenerYCimaTorre(int desp) {
            int n = torre.size();
            return (int) (sueloY - n * alto + desp);
        }

        private int obtenerYPajaro(Pajaro pj, int desp) {
            int yColgando = obtenerYBloqueColgando(desp);
            int yCima = obtenerYCimaTorre(desp);
            int yInferior = Math.min(yCima - 10, yColgando + (int) alto + 14);
            int ySuperior = Math.min(yInferior - 10, yColgando + (int) alto + 4);
            return (int) (ySuperior + pj.yRelativaHueco * Math.max(12, yInferior - ySuperior));
        }

        private boolean aplastoPajaroAlSoltar() {
            int desp = obtenerDesplazamientoY();
            double xMin = gruaX - 4;
            double xMax = gruaX + ancho + 4;
            for (Pajaro pj : pajaros) {
                int py = obtenerYPajaro(pj, desp);
                if (pj.x >= xMin && pj.x <= xMax && py >= obtenerYBloqueColgando(desp) - 6 && py <= obtenerYCimaTorre(desp) + 6) {
                    return true;
                }
            }
            return false;
        }

        private void prepararCelebracionEnTorre() {
            int maxIndicePiso = Math.max(1, torre.size() - 1);
            for (int i = 0; i < personas.size(); i++) {
                Persona p = personas.get(i);
                int idx = 1 + (i % maxIndicePiso);
                Bloque b = torre.get(idx);
                p.pisoAsignado = idx;
                double margen = Math.min(12.0, b.an / 4.0);
                double util = Math.max(8.0, b.an - margen * 2);
                p.offsetRelativo = margen + (util * ((i + 0.5) / personas.size()));
            }
        }

        private void activarAvisoClima(Clima c) {
            avisoClima = (c == Clima.RAFAGA) ? "AVISO: ¡Rafagas de viento!" : (c == Clima.BRISA) ? "AVISO: Brisa en el cielo" : "AVISO: Tiempo calmo";
            ticksAvisoClima = 110;
        }

        private void reiniciar() {
            torre.clear(); ancho = 180; pts = 0; gameOver = false; victoria = false; markov.actual = Clima.CALMA;
            avisoClima = ""; ticksAvisoClima = 0; msg = "Meta: " + PISOS_META + " pisos | Espera que pasen los pajaros";
            for (int i = 0; i < pajaros.size(); i++) {
                Pajaro pj = pajaros.get(i);
                pj.x = -40 - i * 240;
                pj.yRelativaHueco = 0.25 + i * 0.25;
            }
            torre.add(new Bloque(0, (820 - ancho) / 2.0, ancho, alto, raiz, null));
            actualTipo = raiz.hijos.get(0);
            ui();
        }

        private void soltar() {
            if (gameOver || victoria) return;

            if (aplastoPajaroAlSoltar()) {
                gameOver = true;
                msg = "¡PERDISTE! Aplastaste un pajarito al soltar el piso.";
                ui();
                return;
            }

            Bloque ant = torre.get(torre.size() - 1);
            double ini = Math.max(gruaX, ant.x), fin = Math.min(gruaX + ancho, ant.x + ant.an), sol = fin - ini;
            if (sol < 22) { gameOver = true; msg = "COLAPSO en piso " + (torre.size() - 1); ui(); return; }
            if (Math.abs(gruaX - ant.x) < 8) { ini = ant.x; sol = ant.an; pts += 10; msg = "Perfecto! +10"; } else msg = "Apoyo: " + (int) sol + " px";
            ancho = sol;
            torre.add(new Bloque(torre.size(), ini, ancho, alto, actualTipo, ant));
            pts += actualTipo.pts;

            int pisosActuales = torre.size() - 1;
            if (pisosActuales >= PISOS_META) {
                victoria = true;
                pts += 100;
                prepararCelebracionEnTorre();
                msg = "¡HOGAR LISTO! Todos celebran en los " + PISOS_META + " pisos (+100 bonus)";
                guardarRecord(nombreJugador, pts);
                ui();
                return;
            }

            Clima antClima = markov.actual;
            Clima sigClima = markov.siguiente();
            if (sigClima != antClima) activarAvisoClima(sigClima);
            ui();
        }

        private void ui() {
            int pisos = torre.size() - 1;
            String momento = pisos < 3 ? "Dia" : (pisos < 6 ? "Atardecer" : "Noche");
            String recordTxt = ranking.isEmpty() ? "Sin record" : "Record: " + ranking.get(0).nombre + " (" + ranking.get(0).puntos + ")";
            lbl1.setText("Jugador: " + nombreJugador + " | Pisos: " + pisos + "/" + PISOS_META + " (" + momento + ") | Pts: " + pts + " | " + recordTxt + " | Arbol: " + actualTipo.nom);
            lbl2.setText("Markov: " + markov.actual.desc + " | " + msg);
            pnlBotones.removeAll();
            List<NodoPiso> ops = new ArrayList<>(raiz.hijos);
            for (NodoPiso h : raiz.hijos) ops.addAll(h.hijos);
            for (NodoPiso op : ops) {
                JButton b = new JButton(op.nom); b.setFocusable(false);
                b.addActionListener(e -> { actualTipo = op; ui(); });
                pnlBotones.add(b);
            }
            pnlBotones.revalidate(); pnlBotones.repaint();
        }

        class CanvasJuego extends JPanel {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                int n = torre.size(), pisos = n - 1, desp = obtenerDesplazamientoY();
                float osc = Math.min(1.0f, pisos / (float) PISOS_META);

                g2.setPaint(new GradientPaint(0, 0,
                    new Color((int) (30 * (1 - osc) + 8 * osc), (int) (95 * (1 - osc) + 12 * osc), (int) (220 * (1 - osc) + 36 * osc)),
                    0, getHeight(),
                    new Color((int) (160 * (1 - osc) + 35 * osc), (int) (215 * (1 - osc) + 42 * osc), (int) (245 * (1 - osc) + 85 * osc))));
                g2.fillRect(0, 0, getWidth(), getHeight());

                if (osc > 0.35f) {
                    g2.setColor(new Color(255, 255, 220, (int) (Math.min(1.0f, (osc - 0.35f) / 0.65f) * 230)));
                    for (int[] est : estrellas) g2.fillOval(est[0], est[1], 3, 3);
                }

                if (markov.actual == Clima.CALMA) {
                    if (osc < 0.45f) { g2.setColor(new Color(255, 220, 90, 220)); g2.fillOval(90, 50, 44, 44); }
                    else { g2.setColor(new Color(235, 240, 255, (int) (65 + osc * 75))); g2.fillOval(90, 50, 40, 40); }
                }

                if (markov.actual == Clima.BRISA || markov.actual == Clima.RAFAGA) {
                    boolean raf = (markov.actual == Clima.RAFAGA);
                    g2.setStroke(new BasicStroke(raf ? 2.4f : 1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(raf ? new Color(255, 255, 255, 175) : new Color(255, 255, 255, 105));
                    for (LineaViento lv : viento) {
                        int lx = (int) lv.x, ly = (int) lv.y, len = (int) lv.largo;
                        g2.drawLine(lx - len, ly, lx, ly);
                        if (raf) g2.drawLine(lx - len / 2, ly + 6, lx + 8, ly + 4);
                    }
                }

                int ys = (int) sueloY + desp;
                if (ys < getHeight()) {
                    g2.setColor(new Color((int) (88 * (1 - osc) + 25 * osc), (int) (165 * (1 - osc) + 55 * osc), (int) (82 * (1 - osc) + 35 * osc)));
                    g2.fillRect(0, ys, getWidth(), getHeight() - ys);
                }

                int gx = getWidth() - 105, gy0 = 55;
                if (ys > gy0) {
                    g2.setColor(new Color(241, 196, 15));
                    g2.drawRect(gx - 10, gy0, 20, Math.max(0, ys - gy0));
                    int yb = obtenerYBloqueColgando(desp);
                    g2.drawLine(gx - 25, gy0, gx + 25, gy0);
                    g2.setColor(osc > 0.5f ? Color.LIGHT_GRAY : Color.DARK_GRAY);
                    g2.drawLine((int) (gruaX + ancho / 2.0), gy0, (int) (gruaX + ancho / 2.0), yb);
                }

                for (int i = 0; i < n; i++) {
                    Bloque b = torre.get(i);
                    int bx = (int) b.x, by = (int) (sueloY - (i + 1) * alto + desp);
                    g2.setColor(b.tipo.pared); g2.fillRoundRect(bx, by, (int) b.an, (int) b.al - 2, 6, 6);
                    boolean luz = osc > 0.45f && (i + (int) bx) % 2 == 0;
                    g2.setColor(luz ? new Color(255, 225, 90) : b.tipo.vent);
                    for (int wx = bx + 10; wx + 12 < bx + b.an - 6; wx += 22) g2.fillRect(wx, by + 9, 12, 16);
                }

                if (!gameOver && !victoria) {
                    int yb = obtenerYBloqueColgando(desp);
                    g2.setColor(actualTipo.pared); g2.fillRoundRect((int) gruaX, yb, (int) ancho, (int) alto - 2, 6, 6);
                }

                if (!victoria) {
                    int gp = (int) (60 * (1 - osc) + 170 * osc);
                    g2.setColor(new Color(gp, gp, gp));
                    g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    for (Pajaro pj : pajaros) {
                        int x = (int) pj.x;
                        int y = obtenerYPajaro(pj, desp);
                        int a = (int) (Math.sin(pj.ala) * 5);
                        g2.drawLine(x - 7, y - a, x, y);
                        g2.drawLine(x, y, x + 7, y - a);
                    }
                }

                for (Persona p : personas) {
                    int px, py;
                    if (victoria && p.pisoAsignado >= 0 && p.pisoAsignado < torre.size()) {
                        Bloque b = torre.get(p.pisoAsignado);
                        double posX = b.x + Math.min(Math.max(4.0, p.offsetRelativo), Math.max(4.0, b.an - 4.0));
                        px = (int) posX;
                        int basePisoY = (int) (sueloY - p.pisoAsignado * alto + desp);
                        int salto = (int) (Math.abs(Math.sin(p.paso * 1.8)) * 9);
                        py = basePisoY - salto;
                    } else {
                        px = (int) p.x;
                        py = ys;
                    }

                    int ps = victoria ? (int) (Math.sin(p.paso * 2.2) * 5) : (int) (Math.sin(p.paso) * 4);
                    g2.setColor(osc > 0.5f ? Color.LIGHT_GRAY : Color.DARK_GRAY);
                    g2.setStroke(new BasicStroke(2.5f));
                    g2.drawLine(px, py - 10, px - ps, py);
                    g2.drawLine(px, py - 10, px + ps, py);

                    if (victoria) {
                        int brazoOsc = (int) (Math.sin(p.paso * 2.5) * 3);
                        g2.drawLine(px - 4, py - 19, px - 9, py - 27 + brazoOsc);
                        g2.drawLine(px + 4, py - 19, px + 9, py - 27 - brazoOsc);
                    }

                    g2.setColor(p.col);
                    g2.fillRect(px - 4, py - 21, 8, 11);
                    g2.setColor(new Color(245, 203, 167));
                    g2.fillOval(px - 4, py - 29, 8, 8);
                }

                if (ticksAvisoClima > 0 && !avisoClima.isEmpty()) {
                    g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                    int tw = g2.getFontMetrics().stringWidth(avisoClima), bw = tw + 28, bx = (getWidth() - bw) / 2;
                    g2.setColor(new Color(20, 28, 38, 210)); g2.fillRoundRect(bx, 18, bw, 30, 12, 12);
                    g2.setColor(markov.actual == Clima.RAFAGA ? new Color(255, 118, 117) : new Color(129, 236, 236));
                    g2.drawRoundRect(bx, 18, bw, 30, 12, 12);
                    g2.setColor(Color.WHITE); g2.drawString(avisoClima, bx + 14, 38);
                }

                if (victoria) {
                    g2.setColor(new Color(20, 30, 25, 165));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setColor(new Color(46, 204, 113));
                    g2.setFont(new Font("SansSerif", Font.BOLD, 26));
                    g2.drawString("¡HOGAR COMPLETADO! TODOS TIENEN CASA", 130, 72);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("SansSerif", Font.PLAIN, 17));
                    g2.drawString("8/8 pisos construidos | Puntaje final: " + pts, 250, 98);

                    if (!ranking.isEmpty()) {
                        g2.setColor(new Color(255, 234, 167));
                        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
                        g2.drawString("TOP VICTORIAS:", 335, 130);
                        g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
                        int maxMostrar = Math.min(5, ranking.size());
                        for (int i = 0; i < maxMostrar; i++) {
                            RegistroPuntaje r = ranking.get(i);
                            g2.drawString((i + 1) + ". " + r.nombre + " - " + r.puntos + " pts", 325, 152 + i * 20);
                        }
                    }
                } else if (gameOver) {
                    g2.setColor(Color.RED); g2.setFont(new Font("SansSerif", Font.BOLD, 26));
                    g2.drawString(msg.startsWith("¡PERDISTE!") ? "PERDISTE - PAJARITO APLASTADO" : "TORRE COLAPSADA - PISOS: " + pisos, 150, 240);
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaJuego().setVisible(true));
    }
}
