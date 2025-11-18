package com.example.myapplication;

import android.content.Context;
import android.os.SystemClock;
import org.tensorflow.lite.support.label.Category;
import org.tensorflow.lite.task.core.BaseOptions;
import org.tensorflow.lite.task.text.nlclassifier.BertNLClassifier;
import org.tensorflow.lite.task.text.nlclassifier.NLClassifier;
import java.util.concurrent.ScheduledThreadPoolExecutor;


//import android.content.Context;
//import org.tensorflow.lite.task.text.nlclassifier.NLClassifier;
//import org.tensorflow.lite.task.core.BaseOptions;
//import org.tensorflow.lite.task.text.nlclassifier.NLClassifierOptions;
import java.util.List;
import org.tensorflow.lite.support.label.Category;
import java.io.IOException;

public class TextClassifier {
    private NLClassifier classifier;

    public TextClassifier(Context context, String modelPath) throws IOException {
        // Create the classifier options
        NLClassifier.NLClassifierOptions options = NLClassifier.NLClassifierOptions.builder()
                .setBaseOptions(BaseOptions.builder().build())
                .build();

        // Initialize the classifier
        classifier = NLClassifier.createFromFileAndOptions(context, modelPath, options);
//        NLClassifier classifier =  NLClassifier.createFromFileAndOptions(context, modelFile, options);
    }

    public List<Category> classify(String text) {
        // Run inference and return results
        return classifier.classify(text);
    }

    public void close() {
        if (classifier != null) {
            classifier.close();
            classifier = null;
        }
    }
}
