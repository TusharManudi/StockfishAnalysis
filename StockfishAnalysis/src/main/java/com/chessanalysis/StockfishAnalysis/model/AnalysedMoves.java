package com.chessanalysis.StockfishAnalysis.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalysedMoves {
    private int moveNo ;
    private String move ;
    private String bestMove ;
    private String score ;
}
