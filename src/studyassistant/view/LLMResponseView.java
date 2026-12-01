package studyassistant.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.*;
import studyassistant.model.LLMResponse;
import studyassistant.model.ModelObserver;
import studyassistant.model.QuerySession;
import studyassistant.model.ResponseStatus;

/**
 * a single reusable response-view class and instantiate one View object per LLM, parameterized by the LLM name.
 */

public class LLMResponseView extends JPanel implements ModelObserver {
	
	private final String modelName;
	private final QuerySession model;
	private final JLabel statusAndTime;
	private final JTextArea responseArea;
	private final JTextArea errorArea;
	private final JScrollPane errorScroll;
	private LLMResponse displayedResponse;
	
	/**
	 * Creates and constructs a response view for the specified LLM and registers it with the model as an observer.
	 * 
	 * @param modelName the name of the LLM associated with this view
	 * @param model the shared QuerySession model
	 */
	public LLMResponseView(String modelName, QuerySession model)
	{
		this.modelName = modelName;
		this.model = model;
		
		setLayout(new BorderLayout());
		
		JLabel modelLabel = new JLabel(modelName);
		statusAndTime = new JLabel(ResponseStatus.WAITING.toString());
		
		responseArea = new JTextArea(8,25);
		responseArea.setEditable(false);

		errorArea = new JTextArea(2, 25);
		errorArea.setEditable(false);
		errorArea.setLineWrap(true);
		errorArea.setWrapStyleWord(true);
		errorScroll = new JScrollPane(errorArea);
		errorScroll.setBorder(BorderFactory.createTitledBorder("Error details"));
		errorScroll.setVisible(false);
		
		JPanel panel = new JPanel(new GridLayout(2,1));
		panel.add(modelLabel);
		panel.add(statusAndTime);
		
		JScrollPane scroll = new JScrollPane(responseArea);
		add(panel, BorderLayout.NORTH);
		add(scroll, BorderLayout.CENTER);
		add(errorScroll, BorderLayout.SOUTH);

		model.addObserver(this);
		modelChanged();
	}
	
	/**
	 * Refreshes this model's status, answer, and any error details.
	 */
	@Override
	public void modelChanged() {
		LLMResponse response = model.getResponse(modelName);
		if (response == displayedResponse) {
			return;
		}
		displayedResponse = response;

		ResponseStatus status = response == null ? ResponseStatus.WAITING : response.getStatus();
		if (status == ResponseStatus.SUCCESS) {
			statusAndTime.setText(status + " - " + response.getResponseTimeMs() + " ms");
			responseArea.setText(response.getText());
		} else {
			statusAndTime.setText(status.toString());
			responseArea.setText(null);
		}

		String error = response == null ? null : response.getErrorMessage();
		errorArea.setText(error);
		errorArea.setCaretPosition(0);
		errorScroll.setVisible(error != null && !error.isBlank());
	}
}
