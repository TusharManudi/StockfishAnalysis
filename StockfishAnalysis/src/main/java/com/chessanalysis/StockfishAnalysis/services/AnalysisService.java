package com.chessanalysis.StockfishAnalysis.services;

import com.chessanalysis.StockfishAnalysis.model.AnalysedMoves;
import com.chessanalysis.StockfishAnalysis.model.GameAnalysis;
import com.chessanalysis.StockfishAnalysis.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnalysisService {
    private final GameRepository gameRepository;
    private final StockFishService stockFishService;
    public GameAnalysis getAnalysisReport(UUID gameId , List<String> moves){
        int defaultDepth = 12 ;
        stockFishService.start();
        List<AnalysedMoves> results = new ArrayList<>() ;

        /*
        Will build the moves step by step so that can be sent to evaluation
         */
        StringBuilder soFar = new StringBuilder() ;

        int moveN0 = 1 ;
        for(String move : moves){
            StockFishService.UciResult result = stockFishService.goDepthFromStartpos(soFar.toString(), defaultDepth);
            results.add(AnalysedMoves.builder()
                            .moveNo(moveN0++)
                            .move(move)
                            .bestMove(result.getBestMove())
                            .score(result.prettyScore())
                            .build());

            if(!soFar.isEmpty()){
                soFar.append(" ") ;
                soFar.append(move) ;
            }
        }
        GameAnalysis analysis = GameAnalysis.builder()
                .gameId(gameId)
                .movesList(results)
                .build() ;

        gameRepository.save(analysis);
        return analysis;

    }

    public GameAnalysis getAnalysisById(UUID gameId){
        return gameRepository.findByGameId(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found"));
    }
}
