package com.chessanalysis.StockfishAnalysis.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "analysis-report")
public class GameAnalysis {
    @Id
    private String analysisId;
    private UUID gameId;
    private List<AnalysedMoves> movesList ;
}
