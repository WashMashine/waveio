package vorlage.audio;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class wave_io {
	
	public static void main(String[] args) {
		
		// Es werden mindestens 2 Argumente erwartet:
		// <in.wav> <out.wav>
		// Optional: 3. Argument: [bitsToReduce]
		if (args.length < 2) {
			System.err.println("Verwendung: java wave_io <in.wav> <out.wav> [bitsToReduce]");
			return;
		}

		try {
			// Argumente einlesen
			String inFilename  = args[0]; // Audio-Datei zum Einlesen
			String outFilename = args[1]; // Audio-Datei zum Schreiben

			// Optional: Wieviele Bits reduzieren?
			int bitsToReduce = 0;
			if (args.length >= 3) {
				bitsToReduce = Integer.parseInt(args[2]);  // z.B. 1, 2, 4, 8 ...
			}

			// WAV einlesen
			WavFile readWavFile = WavFile.read_wav(inFilename);

			// Anzahl Frames
			long numFrames   = readWavFile.getNumFrames();
			// Kanäle
			int  numChannels = readWavFile.getNumChannels();
			// Gültige Bits
			int  validBits   = readWavFile.getValidBits();
			// Sample Rate
			long sampleRate  = readWavFile.getSampleRate();

			// Hier liegen die Samples (16 Bit, short[])
			short[] s = (short[]) readWavFile.sound;

			// *** Bitreduzierung ***
			if (bitsToReduce > 0) {
				int factor = (int) Math.pow(2, bitsToReduce); // 2^bitsToReduce
				for (int i = 0; i < s.length; i++) {
					int v = s[i];              // nach int heben, damit nichts schiefgeht
					v = (v / factor) * factor; // erst teilen, dann wieder multiplizieren
					s[i] = (short) v;
				}
			}

			// Optional: Samples zusätzlich als Text speichern (wie bisher)
			String txtFilename = inFilename.replace(".wav", "") + "_samples.txt";
			try (BufferedWriter w = new BufferedWriter(new FileWriter(txtFilename))) {
				for (int i = 0; i < s.length; i++) {
					w.write(s[i] + "");
					w.newLine();
				}
			}
			System.out.println("Samples gespeichert in: " + txtFilename);

			// WAV-Datei schreiben
			WavFile.write_wav(outFilename, numChannels, numFrames, validBits, sampleRate, s);

			System.out.println("Bitreduziertes File gespeichert als: " + outFilename);

		} catch (IOException | WavFileException e) {
			e.printStackTrace();
		}
	}
}
