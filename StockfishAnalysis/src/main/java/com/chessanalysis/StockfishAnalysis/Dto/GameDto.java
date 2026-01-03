package com.chessanalysis.StockfishAnalysis.Dto;

import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
public class GameDto {
    private UUID gameId;
    private List<String> moves ;
}
