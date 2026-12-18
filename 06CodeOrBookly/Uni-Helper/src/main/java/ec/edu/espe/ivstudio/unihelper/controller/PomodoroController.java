/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ivstudio.unihelper.controller;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import ec.edu.espe.ivstudio.unihelper.model.MongoConnection;
import java.awt.Toolkit;
import java.time.LocalDate;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.Timer;
import org.bson.Document;

/**
 *
 * @author Nohemi Tocagon, IV Studio, @ESPE
 */
public class PomodoroController {

    private int studySeconds;
    private int breakSeconds;
    private int remainingSeconds;
    private boolean isStudyPhase = true;
    private final Timer timer;

    private final Consumer<String> onTimeUpdate;
    private final Consumer<String> onPhaseChange;
    private final IntConsumer onProgressUpdate;
    private final Runnable onSessionFinished;


    public PomodoroController(
            int studyMinutes,
            int breakMinutes,
            Consumer<String> onTimeUpdate,
            Consumer<String> onPhaseChange,
            IntConsumer onProgressUpdate,
            Runnable onSessionFinished
    ) {
        this.studySeconds = studyMinutes * 60;
        this.breakSeconds = breakMinutes * 60;
        this.remainingSeconds = this.studySeconds;
        this.onTimeUpdate = onTimeUpdate;
        this.onPhaseChange = onPhaseChange;
        this.onProgressUpdate = onProgressUpdate;
        this.onSessionFinished = onSessionFinished;

        this.timer = new Timer(1000, e -> tick());

        updateView();
        onPhaseChange.accept("Study Time");
    }

    private void tick() {
        System.out.println("Tick: " + remainingSeconds);
        if (remainingSeconds > 0) {
            remainingSeconds--;
            updateView();
        } else {
            timer.stop();
            Toolkit.getDefaultToolkit().beep();
            if (onSessionFinished != null) {
                onSessionFinished.run();
            }
            switchPhase();
        }
    }

    private void switchPhase() {
        isStudyPhase = !isStudyPhase;
        remainingSeconds = isStudyPhase ? studySeconds : breakSeconds;
        onPhaseChange.accept(isStudyPhase ? "Study Time" : "Break Time");
        updateView();
    }

    private void updateView() {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;
        onTimeUpdate.accept(String.format("%02d:%02d", minutes, seconds));

        if (onProgressUpdate != null) {
            int totalPhaseSeconds = isStudyPhase ? studySeconds : breakSeconds;
            int progress = (totalPhaseSeconds > 0)
                    ? (int) (((double) remainingSeconds / totalPhaseSeconds) * 100)
                    : 0;
            onProgressUpdate.accept(progress);
        }
    }

    public void setDurations(int studyMinutes, int breakMinutes) {
        this.studySeconds = Math.max(1, studyMinutes) * 60;
        this.breakSeconds = Math.max(1, breakMinutes) * 60;
        this.isStudyPhase = true;
        this.remainingSeconds = this.studySeconds;
        timer.stop();
        onPhaseChange.accept("Study Time");
        updateView();
    }

    public void start() {
        if (!timer.isRunning()) {
            timer.start();
        }
    }

    public void pause() {
        timer.stop();
    }

    public void reset() {
        timer.stop();
        remainingSeconds = isStudyPhase ? studySeconds : breakSeconds;
        updateView();
    }

    public boolean isStudyPhase() {
        return isStudyPhase;
    }

    public void saveCompletedSessionToMongo() {
        try {
            MongoDatabase database = MongoConnection.getDatabase();
            MongoCollection<Document> sessionsCol = database.getCollection("pomodoro_sessions");

            String currentUser = MongoConnection.currentUser;
            int minutes = studySeconds / 60;

            Document sessionDoc = new Document("username", currentUser)
                    .append("studyMinutes", minutes)
                    .append("breakMinutes", breakSeconds / 60)
                    .append("date", LocalDate.now().toString())
                    .append("status", "Completed");

            sessionsCol.insertOne(sessionDoc);
        } catch (Exception e) {
            System.err.println("Error saving Pomodoro session to MongoDB: " + e.getMessage());
        }
    }
}
