package com.chessanalysis.StockfishAnalysis.repository;

import com.chessanalysis.StockfishAnalysis.model.GameAnalysis;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GameRepository extends MongoRepository<GameAnalysis, String> {
    Optional<GameAnalysis>  findByGameId(UUID gameId);
}
