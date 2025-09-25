package com.boptimum.kb.ui;

import com.boptimum.kb.services.KbAgent;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.listbox.MultiSelectListBox;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.messages.MessageList;
import com.vaadin.flow.component.messages.MessageListItem;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.router.Route;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Route("")
public class KbView extends SplitLayout {

    private final KbAgent assistant;
    private final String chatId = UUID.randomUUID().toString();
    private UI ui;

    public KbView(KbAgent assistant) {
        this.assistant = assistant;
        setSizeFull();
        setOrientation(Orientation.HORIZONTAL);
        setSplitterPosition(30);
        addToPrimary(createChatLayout());
        addToSecondary(createTrainingLayout());
    }

    private Component createChatLayout() {
        var chatLayout = new VerticalLayout();
        var messageList = new MessageList();
        var messageInput = new MessageInput();
        messageList.setMarkdown(true);
        chatLayout.setPadding(false);
        messageInput.setWidthFull();
        messageInput.addSubmitListener(e -> handleMessageInput(e.getValue(), messageList));
        chatLayout.addAndExpand(messageList);
        chatLayout.add(messageInput);
        return chatLayout;
    }

    private Component createTrainingLayout() {
        var trainingLayout = new VerticalLayout();
//        var fileLabel = new Label("Feeding File: ");
        var fileList = new MultiSelectListBox<>();
        fileList.setItems("file 1",  "file 2", "file 3", "file 4", "file 5", "file 6");
        trainingLayout.add(fileList);
        return trainingLayout;
    }

    private void handleMessageInput(String userMessage, MessageList messageList) {
        var userMessageItem = new MessageListItem(userMessage, null, "You");
        userMessageItem.setUserColorIndex(1);
        messageList.addItem(userMessageItem);
        var first = new AtomicBoolean(true);
        var responseItem = new MessageListItem("", null, "Assistant");
        responseItem.setUserColorIndex(2);
        assistant
            .chat(chatId, userMessage, this)
            .doOnComplete(() -> log.info("Response of {}", userMessage))
            .subscribe(token -> ui.access(() -> {
                if (first.get()) {
                    responseItem.setText(token);
                    messageList.addItem(responseItem);
                    first.set(false);
                } else {
                    responseItem.appendText(token);
                }
            }));
    }

    @Tool(description = "remember it please")
    public void acceptAsKnowledge() {

    }


    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        this.ui = attachEvent.getUI();
    }

    @Override
    protected void onDetach(DetachEvent detachEvent) {
        super.onDetach(detachEvent);
        this.ui = null;
    }
}
