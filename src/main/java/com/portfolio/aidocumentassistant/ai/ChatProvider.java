package com.portfolio.aidocumentassistant.ai;

import com.portfolio.aidocumentassistant.rag.RetrievedChunk;
import java.util.List;

public interface ChatProvider {
    String answer(String question, String prompt, List<RetrievedChunk> context);
    String name();
}
