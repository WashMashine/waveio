package vorlage.audio;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class wave_io {
	
	public static void main(String[] args) {
	
		if (args.length < 1) {
			try { throw new WavFileException("At least one filename specified  (" + args.length + ")"); }
			catch (WavFileException e1) { e1.printStackTrace(); }
		}
	
		try {
			
			// Argumente einlesen
			String inFilename=args[0];
			
			// Zugriff auf die einzelne Samples im Array readWavFile.sound[i]
			WavFile readWavFile = WavFile.read_wav(inFilename);
			
			// Sample (Bytes) pro Kanal (z. B. links und rechts bei Stereo). 
			long numFrames = readWavFile.getNumFrames(); 
			
			// Anzahl der Kanaäle (mono=1/stereo=2)
			int numChannels = readWavFile.getNumChannels();
			
			// Anzahl Abtastpunkte
			int samples = (int) numFrames * numChannels;
			
			// Bitszahl
			int validBits = readWavFile.getValidBits();
			
			// Abtastrate/Samplerate 
			long sampleRate = readWavFile.getSampleRate();
			
			
			// Implementierung *******************************************************************************************
			String outFilename = inFilename.replace(".wav", "") + "_samples.txt";

			try (BufferedWriter w = new BufferedWriter(new FileWriter(outFilename))) {
				short[] s = (short[]) readWavFile.sound; // sound ist short[]
				for (int i = 0; i < s.length; i++) {
					w.write(s[i] + ""); // Umwandlung in String
					w.newLine();
				}
			}

			System.out.println("Samples gespeichert in: " + outFilename);

			// Speicherung der Ausgabedatei (2.Argument)
			if(args.length == 2)
				WavFile.write_wav(args[1], numChannels, numFrames, validBits, sampleRate, readWavFile.sound);
			
		} catch (IOException | WavFileException e) {
			e.printStackTrace();
		}
	}
}