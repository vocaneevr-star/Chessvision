package com.chessvision;

import java.io.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * Minimal UCI wrapper. Place a legally obtained Stockfish Android executable
 * at app/src/main/assets/stockfish and package it for the device ABI.
 * This scaffold deliberately does not bundle third-party engine binaries.
 */
public class StockfishUci {
    private Process process;
    private BufferedWriter out;
    private BufferedReader in;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();

    public void start() throws Exception {
        File engineFile = new File("/data/local/tmp/stockfish");
        if(!engineFile.exists()) throw new FileNotFoundException(
            "Stockfish binary is not bundled. Add the Android ARM64 engine and extract/copy it first.");
        process=new ProcessBuilder(engineFile.getAbsolutePath()).redirectErrorStream(true).start();
        out=new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
        in=new BufferedReader(new InputStreamReader(process.getInputStream()));
        send("uci"); waitFor("uciok"); send("isready"); waitFor("readyok");
    }
    public void analyze(String position,int depth,Consumer<String> callback) {
        worker.execute(() -> {
            try {
                send("position "+position); send("go depth "+depth);
                String best="";
                String line;
                while((line=in.readLine())!=null) {
                    if(line.startsWith("info ")) best=line;
                    if(line.startsWith("bestmove")) { callback.accept(best+"\n"+line); break; }
                }
            } catch(Exception e) { callback.accept("Ошибка UCI: "+e.getMessage()); }
        });
    }
    private void send(String s)throws IOException { out.write(s); out.newLine(); out.flush(); }
    private void waitFor(String token)throws IOException {
        String line; while((line=in.readLine())!=null) if(line.contains(token)) return;
        throw new IOException("Engine did not answer "+token);
    }
    public void stop(){ try{if(out!=null)send("quit");}catch(Exception ignored){} if(process!=null)process.destroy(); worker.shutdownNow(); }
}
