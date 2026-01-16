// Main

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

public class Main {
	
	public static final int TIMER_MINUTES = 25;
	public static final int TIMER_SECONDS = 0;
	
	private static int minutes = TIMER_MINUTES;
	private static int seconds = TIMER_SECONDS;
	private static boolean timerRunning = false;
	private static boolean stopTimer = false;

	public static void main(String[] args) {
		
		/*
		 * POMODORO TIMER
		 */
		
		// Window Setup:
		
		JFrame window = new JFrame("Pomodoro Timer");
		
		window.setLayout(new GridLayout(3, 1));
		
		Image icon = Toolkit.getDefaultToolkit().getImage(Main.class.getResource("/Resources/pomodoro_tomato.png"));
		
		window.setIconImage(icon);
		window.getContentPane().setBackground(new Color(214, 36, 54));
		
		window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		window.setSize(360, 240);
		window.setResizable(false);
		window.setLocationRelativeTo(null);
		
		// Text that shows time left on timer
		JLabel timerLabel = new JLabel("", SwingConstants.CENTER);
		timerLabel.setFont(new Font("Arial", Font.BOLD, 32));
		displayTime(timerLabel, false);
		
		// Pause Button
		JButton pauseButton = new JButton("Start / Pause");
		pauseButton.setFont(new Font("Arial", Font.BOLD, 24));
		pauseButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				timerRunning = !timerRunning;
				SoundPlayer.playSound("pause_sound.wav");
			}
		});
		pauseButton.setBackground(new Color(214, 36, 54));
		
		// Reset Button
		JButton resetButton = new JButton("Reset");
		resetButton.setFont(new Font("Arial", Font.BOLD, 24));
		resetButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				stopTimer = true; // stops all other timers
				timerLabel.setText("Resetting...");
				
				Timer oneSecondTimer = new Timer(1100, event -> {
					// After 1 second has passed:
					stopTimer = false;
					displayTime(timerLabel, false);
					SoundPlayer.playSound("ding.wav");
					makeTimer(TIMER_MINUTES, TIMER_SECONDS, timerLabel, "Time's Up!");
				});
				oneSecondTimer.setRepeats(false); // only runs once
				oneSecondTimer.start();
			}
		});
		resetButton.setBackground(new Color(214, 36, 54));
		
		// Timer
		makeTimer(TIMER_MINUTES, TIMER_SECONDS, timerLabel, "Time's Up!");
		
		window.add(timerLabel);
		window.add(pauseButton);
		window.add(resetButton);
		window.setVisible(true);

	}
	
	public static void makeTimer(int m, int s, JLabel l, String timeUpMessage) {
		
		// Update the length of the timer
		minutes = m;
		seconds = s;
		
		timerRunning = false; // Starts false so that user can start the timer
		
		int delay = 1000; // milliseconds (1000 ms = 1 second)
		ActionListener taskPerformer = new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				
				// Update Timer:
				
				if(stopTimer) {
					timerRunning = false;
					((Timer)evt.getSource()).stop();
				}
				
				if(timerRunning) { // Only update timer if it's supposed to be updated
					
					seconds--;
					if(seconds < 0) {
						seconds = 59;
						minutes--;
					}
					
					displayTime(l, true); // Update Timer Text
					
					if(minutes <= 0 && seconds <= 0) { // timer runs out
						l.setText(timeUpMessage);
						timerRunning = false;
						SoundPlayer.playSound("timer_finished.wav");
						((Timer)evt.getSource()).stop();
					}
					
				}
			}
		};
		new Timer(delay, taskPerformer).start();
		
	}
	
	public static void displayTime(JLabel l, boolean currentTime) {
		
		// Properly formats and displays the timer's time in the provided JLabel
		
		// currentTime boolean specifies whether the current timer time should be diplayed
		//  -if false, displays the max timer time
		
		String formattedMinutes;
		String formattedSeconds;
		
		if(currentTime) {
			formattedMinutes = minutes + "";
			formattedSeconds = seconds + "";
		}
		else {
			formattedMinutes = TIMER_MINUTES + "";
			formattedSeconds = TIMER_SECONDS + "";
		}
		
		if(Integer.parseInt(formattedSeconds) < 10) {
			formattedSeconds = "0" + formattedSeconds;
		}
		
		l.setText(formattedMinutes + ":" + formattedSeconds);
		
	}

}
