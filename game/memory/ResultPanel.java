package game.memory;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import view.ThemeManager;

public class ResultPanel extends JPanel {

	private MemoryPanel memoryPanel;
	private JPanel resultArea;

	public ResultPanel(MemoryPanel memoryPanel) {

		this.memoryPanel = memoryPanel;

		//바깥배경생성
		setLayout(new BorderLayout());
		setBackground(ThemeManager.DARK_BG);

		//바깥 여백
		setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));//위, 왼쪽, 아래, 오른쪽 순서

		//내부배경생성
		ThemeManager.RoundedPanel innerPanel = new ThemeManager.RoundedPanel(
				ThemeManager.CREAM_BG, ThemeManager.DARK_BG, 3, ThemeManager.ARC_LARGE);
		innerPanel.setLayout(new BorderLayout());

		//제목 생성
		JLabel titleLabel = new JLabel("게임 결과", SwingConstants.CENTER);
		titleLabel.setFont(ThemeManager.titleFont(36));

		//제목 틀 생성
		JPanel titlePanel = new JPanel();
		titlePanel.setOpaque(false);
		titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

		//결과창 생성
		resultArea = new ThemeManager.RoundedPanel(Color.WHITE, Color.BLACK, 2, ThemeManager.ARC_MID);

		//결과창 틀 생성
		JPanel resultWrapper = new JPanel(new BorderLayout());
		resultWrapper.setOpaque(false);
		resultWrapper.setBorder(BorderFactory.createEmptyBorder(10, 100, 10, 100));

		//다시하기, 다른게임 버튼 생성
		ThemeManager.RoundedButton retryBtn = new ThemeManager.RoundedButton(
				"다시 하기", ThemeManager.MAIN_GREEN, Color.WHITE);
		ThemeManager.RoundedButton backBtn = new ThemeManager.RoundedButton(
				"다른 게임 하러 가기", ThemeManager.MAIN_GREEN, Color.WHITE);

		//다시하기, 다른게임 텍스트
		retryBtn.setFont(ThemeManager.titleFont(24));
		backBtn.setFont(ThemeManager.titleFont(24));

		//다시하기, 다른게임 버튼 틀 생성
		JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 30, 0));
		buttonPanel.setOpaque(false);
		buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 120, 10, 120));

		buttonPanel.add(retryBtn);
		buttonPanel.add(backBtn);

		//다시하기 버튼 실행
		retryBtn.addActionListener(e -> {
			memoryPanel.resetGame();
			memoryPanel.showScreen("DIFFICULTY");
		});

		//다른게임 버튼 실행
		backBtn.addActionListener(e -> {
			memoryPanel.goToGameSelect();
		});

		//제목, 결과창, 버튼을 innerPanel 내부로 배치
		innerPanel.add(titlePanel, BorderLayout.NORTH);
		innerPanel.add(resultWrapper, BorderLayout.CENTER);
		innerPanel.add(buttonPanel, BorderLayout.SOUTH);

		titlePanel.add(titleLabel);
		resultWrapper.add(resultArea, BorderLayout.CENTER);

		add(innerPanel, BorderLayout.CENTER);
	}

	//결과창에 결과물 출력
	public void showResult() {

		int memoryTime = memoryPanel.getMemoryTime();
		int shoppingTime = memoryPanel.getShoppingTime();
		int totalTime = memoryTime + shoppingTime;

		resultArea.removeAll();
		resultArea.setLayout(new GridLayout(7, 1, 0, 10));

		String difficulty = memoryPanel.getDifficulty();
		String difficultyText = "";
		if (difficulty.equals("EASY")) difficultyText = "쉬움";
		else if (difficulty.equals("NORMAL")) difficultyText = "보통";
		else if (difficulty.equals("HARD")) difficultyText = "어려움";

		int score = memoryPanel.getScore();

		ArrayList<String> wrongItems = memoryPanel.getWrongItems();
		ArrayList<String> missingItems = memoryPanel.getMissingItems();

		JLabel difficultyLabel = new JLabel("<html>난이도 : <b>" + difficultyText + "</b></html>", SwingConstants.CENTER);

		JLabel scoreLabel = new JLabel("<html>점수 : <b>" + score + "점</b></html>", SwingConstants.CENTER);

		JLabel wrongLabel = new JLabel(
				"<html>잘못 고른 물품 : <b>"
						+ (wrongItems.isEmpty()
						? "없음"
						: String.join(", ", wrongItems))
						+ "</b></html>", SwingConstants.CENTER
		);

		JLabel missingLabel = new JLabel(
				"<html>고르지 못한 물품 : <b>"
						+ (missingItems.isEmpty()
						? "없음"
						: String.join(", ", missingItems))
						+ "</b></html>", SwingConstants.CENTER
		);

		JLabel memoryTimeLabel = new JLabel("<html>물품 암기 시간 : <b>" + formatTime(memoryTime) + "</b></html>", SwingConstants.CENTER);
		JLabel shoppingTimeLabel = new JLabel("<html>진열대 선택 시간 : <b>" + formatTime(shoppingTime) + "</b></html>", SwingConstants.CENTER);
		JLabel totalTimeLabel = new JLabel("<html>총 소요 시간 : <b>" + formatTime(totalTime) + "</b></html>", SwingConstants.CENTER);

		Font resultFont = ThemeManager.bodyFont(22);

		difficultyLabel.setFont(resultFont);
		scoreLabel.setFont(resultFont);
		wrongLabel.setFont(resultFont);
		missingLabel.setFont(resultFont);
		memoryTimeLabel.setFont(resultFont);
		shoppingTimeLabel.setFont(resultFont);
		totalTimeLabel.setFont(resultFont);

		resultArea.add(difficultyLabel);
		resultArea.add(scoreLabel);

		resultArea.add(memoryTimeLabel);
		resultArea.add(shoppingTimeLabel);
		resultArea.add(totalTimeLabel);

		resultArea.add(wrongLabel);
		resultArea.add(missingLabel);

		resultArea.revalidate();
		resultArea.repaint();
	}

	private String formatTime(int totalSeconds) {

		int minute = totalSeconds / 60;
		int second = totalSeconds % 60;

		if (minute > 0) return minute + "분 " + second + "초";
		else return second + "초";
	}
}