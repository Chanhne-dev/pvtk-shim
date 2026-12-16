package com.pvtk.desktop;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Bao quanh System.err: stack trace (hoac dong log) lap lai y het chi in mot lan,
 * kem dong "[... lap lai N lan]". Tat bang -Dpvtk.dedup=false.
 */
final class DedupStream extends OutputStream {
    private final PrintStream out;
    private final ByteArrayOutputStream line = new ByteArrayOutputStream();
    private final List<String> block = new ArrayList<String>();
    private String lastSig = null;
    private int repeat = 0;
    private long lastWrite = System.currentTimeMillis();

    DedupStream(PrintStream out) {
        this.out = out;
        Thread t = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    try {
                        Thread.sleep(300);
                    } catch (InterruptedException e) {
                        return;
                    }
                    idleFlush();
                }
            }
        }, "pvtk-errdedup");
        t.setDaemon(true);
        t.start();
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            public void run() {
                synchronized (DedupStream.this) {
                    if (line.size() > 0) {
                        handleLine(line.toString());
                        line.reset();
                    }
                    if (!block.isEmpty()) {
                        flushBlock();
                    }
                    summary();
                }
            }
        }));
    }

    static void install() {
        if (!"false".equals(System.getProperty("pvtk.dedup"))) {
            System.setErr(new PrintStream(new DedupStream(System.err), true));
        }
    }

    public synchronized void write(int b) {
        lastWrite = System.currentTimeMillis();
        if (b == '\n') {
            String s;
            try {
                s = line.toString("UTF-8");
            } catch (Exception e) {
                s = line.toString();
            }
            line.reset();
            if (s.endsWith("\r")) {
                s = s.substring(0, s.length() - 1);
            }
            handleLine(s);
        } else {
            line.write(b);
        }
    }

    public synchronized void flush() {
    }

    private void handleLine(String s) {
        boolean cont = s.startsWith("\tat ") || s.startsWith("Caused by:") || s.startsWith("\t... ")
                || s.startsWith("Suppressed:") || s.startsWith("\tSuppressed:");
        if (!cont && !block.isEmpty()) {
            flushBlock();
        }
        block.add(s);
    }

    private void flushBlock() {
        StringBuilder sb = new StringBuilder();
        for (String s : block) {
            sb.append(s).append('\n');
        }
        String sig = sb.toString();
        if (sig.equals(lastSig)) {
            repeat++;
        } else {
            summary();
            out.print(sig);
            out.flush();
            lastSig = sig;
        }
        block.clear();
    }

    private void summary() {
        if (repeat > 0) {
            out.println("    [... lap lai y het " + repeat + " lan]");
            out.flush();
            repeat = 0;
        }
    }

    private synchronized void idleFlush() {
        if (System.currentTimeMillis() - lastWrite < 300) {
            return;
        }
        if (!block.isEmpty()) {
            flushBlock();
        }
        summary();
    }
}
