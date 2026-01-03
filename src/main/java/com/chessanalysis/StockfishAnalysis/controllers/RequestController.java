package com.chessanalysis.StockfishAnalysis.controllers;

import com.chessanalysis.StockfishAnalysis.Dto.GameDto;
import com.chessanalysis.StockfishAnalysis.model.GameAnalysis;
import com.chessanalysis.StockfishAnalysis.services.AnalysisService;
import com.chessanalysis.StockfishAnalysis.services.ParsingService;
import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class RequestController {

    private final ParsingService parsingService ;
    private final AnalysisService analysisService ;
    @PostMapping("/api/analyse")
    public ResponseEntity<GameAnalysis> getGameMoves(@RequestBody GameDto gameDto){
        List<String> moves = gameDto.getMoves() ;
        GameAnalysis gameAnalysis = analysisService.getAnalysisReport(gameDto.getGameId() , gameDto.getMoves());
        return new ResponseEntity<>(gameAnalysis, HttpStatus.OK);
    }

    @PostMapping("/api/analyse/pgn")
    public ResponseEntity<String> getPgnMoves(@RequestParam("file") MultipartFile file){

        if(file.isEmpty()){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        try {
            String content = new String(file.getBytes() , StandardCharsets.UTF_8);
            Map<String,Object> map = parsingService.parsePgn(content);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Failed to parse pgn "+e.getMessage()) ;
        }


        return null;
    }

}
