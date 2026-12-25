package com.shatteredpixel.shatteredpixeldungeon.desktop;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.world.WorldGenerator;
import com.shatteredpixel.shatteredpixeldungeon.world.WorldNoise;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Standalone WorldGenerator previewer. It never creates a GameScene, Dungeon, Level,
 * actor, or any other game runtime object. It only samples WorldGenerator and draws
 * the result with AWT/Swing so seeds, terrain, trees and structures can be inspected.
 *
 * Headless usage:
 *   java -cp desktop/build/libs/desktop-4.0.3.jar \
 *     com.shatteredpixel.shatteredpixeldungeon.desktop.WorldPreview \
 *     --seed 12345 --width 640 --height 480 --out world-preview.png
 *
 * With no arguments it opens a small Swing window.
 */
public class WorldPreview {

    static final int DEFAULT_WIDTH = 640;
    static final int DEFAULT_HEIGHT = 480;
    static final int MIN_SIZE = 32;
    static final int MAX_SIZE = 2048;

    //Same hashes as WorldWindowLevel / WorldTreeLayer use for their shared windows.
    private static final long TREE_SALT = 0x7A11E5EEDL;
    private static final long TREE_PHASE_SALT = 0x100L;

    public static void main(String[] args) throws Exception {
        Options opt = Options.parse(args);
        if (opt.help) {
            printUsage();
            return;
        }

        if (opt.out != null || opt.headless) {
            long seed = opt.seedText == null ? randomSeed() : parseSeed(opt.seedText);
            PreviewResult result = render(seed, opt.originX, opt.originY, opt.width, opt.height, opt.drawTrees);
            if (opt.out != null) {
                writePng(result.image, opt.out);
            }
            System.out.println(result.summary(seed, opt));
            return;
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new PreviewFrame();
            }
        });
    }

    static long randomSeed() {
        return ThreadLocalRandom.current().nextLong(DungeonSeed.TOTAL_SEEDS);
    }

    static long parseSeed(String text) {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) return randomSeed();
        long seed = DungeonSeed.convertFromText(value);
        if (seed < 0) seed += DungeonSeed.TOTAL_SEEDS;
        return seed;
    }

    static String seedLabel(long seed) {
        String code = "?";
        if (seed >= 0 && seed < DungeonSeed.TOTAL_SEEDS) {
            try {
                code = DungeonSeed.convertToCode(seed);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return seed + " (" + code + ")";
    }

    static PreviewResult render(long seed, int originX, int originY, int width, int height, boolean drawTrees) {
        WorldGenerator gen = new WorldGenerator(seed);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        int[] pixels = ((DataBufferInt)image.getRaster().getDataBuffer()).getData();

        int[] terrainCounts = new int[64];
        int treeCount = 0;
        for (int y = 0; y < height; y++) {
            int wy = originY + y;
            for (int x = 0; x < width; x++) {
                int wx = originX + x;
                int terrain = gen.terrainAt(wx, wy);
                if (terrain >= 0 && terrain < terrainCounts.length) terrainCounts[terrain]++;
                int color = colorFor(terrain);
                if (drawTrees && terrain == Terrain.GRASS && hasTree(gen, seed, wx, wy)) {
                    color = 0x234d1f;
                    treeCount++;
                }
                pixels[y * width + x] = color;
            }
        }

        ArrayList<Structure> structures = findStructures(gen, originX, originY, width, height);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        for (Structure s : structures) {
            int cx = s.centerX - originX;
            int cy = s.centerY - originY;
            int r = Math.max(2, Math.round(s.radius));
            g.setColor(new Color(structureColor(s.type)));
            g.drawOval(cx - r, cy - r, r * 2, r * 2);
            g.drawLine(cx - 2, cy, cx + 2, cy);
            g.drawLine(cx, cy - 2, cx, cy + 2);
        }
        g.dispose();

        return new PreviewResult(image, terrainCounts, treeCount, structures);
    }

    private static boolean hasTree(WorldGenerator gen, long seed, int wx, int wy) {
        long h = WorldNoise.mix(seed ^ TREE_SALT
                ^ (wx * 0x9E3779B97F4A7C15L) ^ (wy * 0xC2B2AE3D27D4EB4FL));
        float roll = ((h >>> 32) & 0xFFFF) / 65535f;
        if (roll >= 0.10f) return false;
        return roll < gen.treeDensity(wx, wy);
    }

    private static ArrayList<Structure> findStructures(WorldGenerator gen, int originX, int originY, int width, int height) {
        ArrayList<Structure> result = new ArrayList<>();
        int minRx = Math.floorDiv(originX, WorldGenerator.REGION) - 1;
        int maxRx = Math.floorDiv(originX + width - 1, WorldGenerator.REGION) + 1;
        int minRy = Math.floorDiv(originY, WorldGenerator.REGION) - 1;
        int maxRy = Math.floorDiv(originY + height - 1, WorldGenerator.REGION) + 1;
        for (int ry = minRy; ry <= maxRy; ry++) {
            for (int rx = minRx; rx <= maxRx; rx++) {
                int type = gen.structureTypeAt(rx, ry);
                if (type == WorldGenerator.STRUCT_NONE) continue;
                int cx = gen.structureCenterX(rx, ry);
                int cy = gen.structureCenterY(rx, ry);
                float radius = gen.structureRadius(rx, ry);
                int left = originX - (int)Math.ceil(radius);
                int right = originX + width + (int)Math.ceil(radius);
                int top = originY - (int)Math.ceil(radius);
                int bottom = originY + height + (int)Math.ceil(radius);
                if (cx < left || cx > right || cy < top || cy > bottom) continue;
                result.add(new Structure(type, rx, ry, cx, cy, radius));
            }
        }
        return result;
    }

    private static int colorFor(int terrain) {
        switch (terrain) {
            case Terrain.DEEP_WATER: return 0x143f66;
            case Terrain.WATER:      return 0x2f7fb8;
            case Terrain.EMPTY_SP:   return 0xd8c27a;
            case Terrain.GRASS:      return 0x4f8a3a;
            case Terrain.HIGH_GRASS: return 0x3d6f2d;
            case Terrain.EMPTY:      return 0x8a7a55;
            case Terrain.WALL:       return 0x6a6a6a;
            default:                 return 0x555555;
        }
    }

    private static int structureColor(int type) {
        switch (type) {
            case WorldGenerator.STRUCT_POND: return 0x9ff1ff;
            case WorldGenerator.STRUCT_ROCK: return 0xf2f2f2;
            case WorldGenerator.STRUCT_GROVE: return 0x00e05a;
            case WorldGenerator.STRUCT_CLEARING: return 0xffd24a;
            default: return 0xffffff;
        }
    }

    static String structureName(int type) {
        switch (type) {
            case WorldGenerator.STRUCT_POND: return "POND";
            case WorldGenerator.STRUCT_ROCK: return "ROCK";
            case WorldGenerator.STRUCT_GROVE: return "GROVE";
            case WorldGenerator.STRUCT_CLEARING: return "CLEARING";
            default: return "NONE";
        }
    }

    static String terrainName(int terrain) {
        switch (terrain) {
            case Terrain.DEEP_WATER: return "deep water";
            case Terrain.WATER: return "water";
            case Terrain.EMPTY_SP: return "sand";
            case Terrain.GRASS: return "grass";
            case Terrain.HIGH_GRASS: return "high grass";
            case Terrain.EMPTY: return "dirt";
            case Terrain.WALL: return "rock wall";
            default: return "terrain " + terrain;
        }
    }

    private static void writePng(BufferedImage image, String path) throws IOException {
        File file = new File(path);
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null) parent.mkdirs();
        if (!ImageIO.write(image, "png", file)) {
            throw new IOException("PNG writer not available");
        }
    }

    private static void printUsage() {
        System.out.println("WorldGenerator previewer (does not start a game scene)");
        System.out.println("Usage:");
        System.out.println("  [no arguments]                         open Swing preview");
        System.out.println("  --seed <number|seed-code|text>         seed to preview");
        System.out.println("  --width <tiles>  --height <tiles>      map area (default 640x480)");
        System.out.println("  --x <worldX>  --y <worldY>             top-left world coordinate; default centered on 0,0");
        System.out.println("  --out <file.png>                       render headlessly and save a PNG");
        System.out.println("  --headless                             print the summary without opening a window");
        System.out.println("  --no-trees                             do not overlay tree positions");
        System.out.println("  --help");
    }

    static final class Options {
        String seedText;
        int width = DEFAULT_WIDTH;
        int height = DEFAULT_HEIGHT;
        int originX, originY;
        boolean xSet, ySet;
        String out;
        boolean headless;
        boolean drawTrees = true;
        boolean help;

        static Options parse(String[] args) {
            Options opt = new Options();
            for (int i = 0; i < args.length; i++) {
                String a = args[i];
                if ("--help".equals(a) || "-h".equals(a)) {
                    opt.help = true;
                } else if ("--seed".equals(a) && i + 1 < args.length) {
                    opt.seedText = args[++i];
                } else if ("--width".equals(a) && i + 1 < args.length) {
                    opt.width = parseInt(args[++i], opt.width);
                } else if ("--height".equals(a) && i + 1 < args.length) {
                    opt.height = parseInt(args[++i], opt.height);
                } else if ("--x".equals(a) && i + 1 < args.length) {
                    opt.originX = parseInt(args[++i], 0);
                    opt.xSet = true;
                } else if ("--y".equals(a) && i + 1 < args.length) {
                    opt.originY = parseInt(args[++i], 0);
                    opt.ySet = true;
                } else if ("--out".equals(a) && i + 1 < args.length) {
                    opt.out = args[++i];
                } else if ("--headless".equals(a)) {
                    opt.headless = true;
                } else if ("--no-trees".equals(a)) {
                    opt.drawTrees = false;
                } else if (!a.startsWith("--") && opt.seedText == null) {
                    opt.seedText = a;
                }
            }
            opt.width = Math.max(MIN_SIZE, Math.min(MAX_SIZE, opt.width));
            opt.height = Math.max(MIN_SIZE, Math.min(MAX_SIZE, opt.height));
            if (!opt.xSet) opt.originX = -opt.width / 2;
            if (!opt.ySet) opt.originY = -opt.height / 2;
            return opt;
        }

        static int parseInt(String s, int fallback) {
            try {
                return Integer.parseInt(s.trim());
            } catch (NumberFormatException e) {
                return fallback;
            }
        }
    }

    static final class PreviewResult {
        final BufferedImage image;
        final int[] terrainCounts;
        final int treeCount;
        final ArrayList<Structure> structures;

        PreviewResult(BufferedImage image, int[] terrainCounts, int treeCount, ArrayList<Structure> structures) {
            this.image = image;
            this.terrainCounts = terrainCounts;
            this.treeCount = treeCount;
            this.structures = structures;
        }

        String summary(long seed, Options opt) {
            StringBuilder sb = new StringBuilder();
            sb.append("Seed: ").append(seedLabel(seed)).append('\n');
            sb.append("Map: ").append(opt.width).append('x').append(opt.height)
                    .append("  origin=(").append(opt.originX).append(',').append(opt.originY).append(")\n");
            sb.append("Terrain:");
            for (int t : new int[]{Terrain.DEEP_WATER, Terrain.WATER, Terrain.EMPTY_SP, Terrain.GRASS,
                    Terrain.HIGH_GRASS, Terrain.EMPTY, Terrain.WALL}) {
                int count = t < terrainCounts.length ? terrainCounts[t] : 0;
                if (count > 0) sb.append(' ').append(terrainName(t)).append('=').append(count);
            }
            sb.append('\n');
            sb.append("Trees: ").append(treeCount).append("  Structures: ").append(structures.size()).append('\n');
            for (Structure s : structures) {
                sb.append("  ").append(structureName(s.type))
                        .append(" region=(").append(s.regionX).append(',').append(s.regionY).append(')')
                        .append(" center=(").append(s.centerX).append(',').append(s.centerY).append(')')
                        .append(" radius=").append(String.format("%.1f", s.radius)).append('\n');
            }
            sb.append("Overlay: dark green=tree, cyan=pond, white=rock,");
            sb.append(" bright green=grove, yellow=clearing\n");
            return sb.toString();
        }
    }

    static final class Structure {
        final int type, regionX, regionY, centerX, centerY;
        final float radius;

        Structure(int type, int regionX, int regionY, int centerX, int centerY, float radius) {
            this.type = type;
            this.regionX = regionX;
            this.regionY = regionY;
            this.centerX = centerX;
            this.centerY = centerY;
            this.radius = radius;
        }
    }

    static final class PreviewFrame extends JFrame {
        private final JTextField seedField = new JTextField("12345", 14);
        private final JTextField widthField = new JTextField(String.valueOf(DEFAULT_WIDTH), 5);
        private final JTextField heightField = new JTextField(String.valueOf(DEFAULT_HEIGHT), 5);
        private final JLabel mapLabel = new JLabel();
        private final JTextArea status = new JTextArea(8, 60);
        private final JButton generateButton = new JButton("Generate");
        private final JButton randomButton = new JButton("Random seed");
        private final JButton saveButton = new JButton("Save PNG");
        private PreviewResult current;
        private long currentSeed;
        private int currentWidth = DEFAULT_WIDTH, currentHeight = DEFAULT_HEIGHT;

        PreviewFrame() {
            super("WorldGenerator Preview (no game scene)");
            setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

            JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
            controls.add(new JLabel("Seed:"));
            controls.add(seedField);
            controls.add(new JLabel("Width:"));
            controls.add(widthField);
            controls.add(new JLabel("Height:"));
            controls.add(heightField);
            controls.add(generateButton);
            controls.add(randomButton);
            controls.add(saveButton);

            mapLabel.setVerticalAlignment(SwingConstants.TOP);
            mapLabel.setHorizontalAlignment(SwingConstants.LEFT);
            JScrollPane scroll = new JScrollPane(mapLabel);
            scroll.getViewport().setBackground(Color.DARK_GRAY);

            status.setEditable(false);
            status.setLineWrap(true);
            status.setWrapStyleWord(true);

            add(controls, BorderLayout.NORTH);
            add(scroll, BorderLayout.CENTER);
            add(new JScrollPane(status), BorderLayout.SOUTH);

            generateButton.addActionListener(this::onGenerate);
            randomButton.addActionListener(this::onRandom);
            saveButton.addActionListener(this::onSave);
            seedField.addActionListener(this::onGenerate);

            pack();
            setLocationRelativeTo(null);
            setVisible(true);
            generate();
        }

        private void onGenerate(ActionEvent ignored) { generate(); }

        private void onRandom(ActionEvent ignored) {
            long seed = randomSeed();
            seedField.setText(DungeonSeed.convertToCode(seed));
            generate();
        }

        private void onSave(ActionEvent ignored) {
            if (current == null) return;
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("world-preview-" + currentSeed + ".png"));
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            try {
                writePng(current.image, chooser.getSelectedFile().getAbsolutePath());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Save failed", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void generate() {
            final String seedText = seedField.getText();
            final int width = Math.max(MIN_SIZE, Math.min(MAX_SIZE, Options.parseInt(widthField.getText(), DEFAULT_WIDTH)));
            final int height = Math.max(MIN_SIZE, Math.min(MAX_SIZE, Options.parseInt(heightField.getText(), DEFAULT_HEIGHT)));
            final long seed = parseSeed(seedText);
            generateButton.setEnabled(false);
            saveButton.setEnabled(false);
            status.setText("Generating seed " + seedLabel(seed) + " ...");
            new SwingWorker<PreviewResult, Void>() {
                @Override
                protected PreviewResult doInBackground() {
                    return render(seed, -width / 2, -height / 2, width, height, true);
                }

                @Override
                protected void done() {
                    try {
                        current = get();
                        currentSeed = seed;
                        currentWidth = width;
                        currentHeight = height;
                        mapLabel.setIcon(new ImageIcon(current.image));
                        Options opt = new Options();
                        opt.width = width;
                        opt.height = height;
                        opt.originX = -width / 2;
                        opt.originY = -height / 2;
                        status.setText(current.summary(seed, opt));
                        status.setCaretPosition(0);
                        saveButton.setEnabled(true);
                    } catch (Exception e) {
                        status.setText("Generation failed: " + e);
                    } finally {
                        generateButton.setEnabled(true);
                    }
                }
            }.execute();
        }
    }
}