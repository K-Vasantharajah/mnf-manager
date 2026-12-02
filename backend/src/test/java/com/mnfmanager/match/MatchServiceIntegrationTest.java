package com.mnfmanager.match;

import com.mnfmanager.TestSeasons;

import com.mnfmanager.BaseIntegrationTest;
import com.mnfmanager.player.Player;
import com.mnfmanager.player.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
public class MatchServiceIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MatchService matchService;

    @Autowired
    private PlayerRepository playerRepository;

    private Player captainA;
    private Player captainB;
    private Player player1;
    private Player player2;
    private Player player3;

    @BeforeEach
    void setUp() {
        captainA = playerRepository.save(Player.builder()
                .name("Captain A")
                .strongFoot("Right")
                .active(true)
                .build());

        captainB = playerRepository.save(Player.builder()
                .name("Captain B")
                .strongFoot("Right")
                .active(true)
                .build());

        player1 = playerRepository.save(Player.builder()
                .name("Player 1")
                .strongFoot("Right")
                .active(true)
                .build());

        player2 = playerRepository.save(Player.builder()
                .name("Player 2")
                .strongFoot("Left")
                .active(true)
                .build());

        player3 = playerRepository.save(Player.builder()
                .name("Player 3")
                .strongFoot("Right")
                .active(true)
                .build());
    }

    @Test
    void shouldCreateMatchWithTeamsAndGoalScorers() {
        CreateMatchRequest request = new CreateMatchRequest();
        request.setMatchDate(LocalDate.of(TestSeasons.CURRENT, 8, 25));
        request.setSeasonYear((short) TestSeasons.CURRENT);
        request.setCaptainAId(captainA.getId());
        request.setCaptainBId(captainB.getId());
        request.setScoreA((short) 3);
        request.setScoreB((short) 1);
        request.setDurationMins((short) 60);
        request.setTeamAPlayerIds(List.of(captainA.getId(), player1.getId()));
        request.setTeamBPlayerIds(List.of(captainB.getId(), player2.getId()));

        CreateMatchRequest.GoalScorerRequest gs = new CreateMatchRequest.GoalScorerRequest();
        gs.setPlayerId(player1.getId());
        gs.setGoals((short) 2);
        gs.setTeam('A');
        request.setGoalScorers(List.of(gs));

        Match saved = matchService.createMatch(request);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getScoreA()).isEqualTo((short) 3);
        assertThat(saved.getScoreB()).isEqualTo((short) 1);
        assertThat(saved.getIsDraw()).isFalse();
        assertThat(saved.getWinner().getId()).isEqualTo(captainA.getId());
        assertThat(saved.getMatchPlayers()).hasSize(4);
        assertThat(saved.getGoalScorers()).hasSize(1);
    }

    @Test
    void shouldRecordDrawCorrectly() {
        CreateMatchRequest request = new CreateMatchRequest();
        request.setMatchDate(LocalDate.of(TestSeasons.CURRENT, 8, 25));
        request.setSeasonYear((short) TestSeasons.CURRENT);
        request.setCaptainAId(captainA.getId());
        request.setCaptainBId(captainB.getId());
        request.setScoreA((short) 2);
        request.setScoreB((short) 2);
        request.setDurationMins((short) 60);
        request.setTeamAPlayerIds(List.of(captainA.getId()));
        request.setTeamBPlayerIds(List.of(captainB.getId()));
        request.setGoalScorers(List.of());

        Match saved = matchService.createMatch(request);

        assertThat(saved.getIsDraw()).isTrue();
        assertThat(saved.getWinner()).isNull();
    }

    @Test
    void shouldUpdatePlayerSeasonStatsOnMatchCreation() {
        CreateMatchRequest request = new CreateMatchRequest();
        request.setMatchDate(LocalDate.of(TestSeasons.CURRENT, 8, 25));
        request.setSeasonYear((short) TestSeasons.CURRENT);
        request.setCaptainAId(captainA.getId());
        request.setCaptainBId(captainB.getId());
        request.setScoreA((short) 4);
        request.setScoreB((short) 2);
        request.setDurationMins((short) 60);
        request.setTeamAPlayerIds(List.of(captainA.getId(), player1.getId()));
        request.setTeamBPlayerIds(List.of(captainB.getId(), player2.getId()));

        CreateMatchRequest.GoalScorerRequest gs = new CreateMatchRequest.GoalScorerRequest();
        gs.setPlayerId(player1.getId());
        gs.setGoals((short) 3);
        gs.setTeam('A');
        request.setGoalScorers(List.of(gs));

        matchService.createMatch(request);

        Player updatedPlayer1 = playerRepository.findByIdWithFullDetails(player1.getId()).orElseThrow();
        assertThat(updatedPlayer1.getSeasonStats()).isNotEmpty();

        var stats = updatedPlayer1.getSeasonStats().stream()
                .filter(s -> s.getSeasonYear() == TestSeasons.CURRENT)
                .findFirst()
                .orElseThrow();

        assertThat(stats.getMatchesPlayed()).isEqualTo((short) 1);
        assertThat(stats.getWins()).isEqualTo((short) 1);
        assertThat(stats.getLosses()).isEqualTo((short) 0);
        assertThat(stats.getGoals()).isEqualTo((short) 3);
    }

    @Test
    void shouldGetMatchesBySeason() {
        CreateMatchRequest request2026 = new CreateMatchRequest();
        request2026.setMatchDate(LocalDate.of(TestSeasons.CURRENT, 8, 25));
        request2026.setSeasonYear((short) TestSeasons.CURRENT);
        request2026.setCaptainAId(captainA.getId());
        request2026.setCaptainBId(captainB.getId());
        request2026.setScoreA((short) 3);
        request2026.setScoreB((short) 1);
        request2026.setTeamAPlayerIds(List.of(captainA.getId()));
        request2026.setTeamBPlayerIds(List.of(captainB.getId()));
        request2026.setGoalScorers(List.of());

        CreateMatchRequest request2025 = new CreateMatchRequest();
        request2025.setMatchDate(LocalDate.of(TestSeasons.PREVIOUS, 8, 25));
        request2025.setSeasonYear((short) TestSeasons.PREVIOUS);
        request2025.setCaptainAId(captainA.getId());
        request2025.setCaptainBId(captainB.getId());
        request2025.setScoreA((short) 2);
        request2025.setScoreB((short) 2);
        request2025.setTeamAPlayerIds(List.of(captainA.getId()));
        request2025.setTeamBPlayerIds(List.of(captainB.getId()));
        request2025.setGoalScorers(List.of());

        matchService.createMatch(request2026);
        matchService.createMatch(request2025);

        List<Match> matches2026 = matchService.getMatchesBySeason((short) TestSeasons.CURRENT);
        List<Match> matches2025 = matchService.getMatchesBySeason((short) TestSeasons.PREVIOUS);

        assertThat(matches2026).hasSize(1);
        assertThat(matches2025).hasSize(1);
        assertThat(matches2026.get(0).getSeasonYear()).isEqualTo((short) TestSeasons.CURRENT);
        assertThat(matches2025.get(0).getSeasonYear()).isEqualTo((short) TestSeasons.PREVIOUS);
    }

    @Test
    void shouldRecordMultipleGoalScorers() {
        CreateMatchRequest request = new CreateMatchRequest();
        request.setMatchDate(LocalDate.of(TestSeasons.CURRENT, 8, 25));
        request.setSeasonYear((short) TestSeasons.CURRENT);
        request.setCaptainAId(captainA.getId());
        request.setCaptainBId(captainB.getId());
        request.setScoreA((short) 5);
        request.setScoreB((short) 2);
        request.setDurationMins((short) 60);
        request.setTeamAPlayerIds(List.of(captainA.getId(), player1.getId(), player3.getId()));
        request.setTeamBPlayerIds(List.of(captainB.getId(), player2.getId()));

        CreateMatchRequest.GoalScorerRequest gs1 = new CreateMatchRequest.GoalScorerRequest();
        gs1.setPlayerId(player1.getId());
        gs1.setGoals((short) 2);
        gs1.setTeam('A');

        CreateMatchRequest.GoalScorerRequest gs2 = new CreateMatchRequest.GoalScorerRequest();
        gs2.setPlayerId(player3.getId());
        gs2.setGoals((short) 3);
        gs2.setTeam('A');

        CreateMatchRequest.GoalScorerRequest gs3 = new CreateMatchRequest.GoalScorerRequest();
        gs3.setPlayerId(player2.getId());
        gs3.setGoals((short) 2);
        gs3.setTeam('B');

        request.setGoalScorers(List.of(gs1, gs2, gs3));

        Match saved = matchService.createMatch(request);

        assertThat(saved.getGoalScorers()).hasSize(3);

        Player updatedPlayer1 = playerRepository.findByIdWithFullDetails(player1.getId()).orElseThrow();
        Player updatedPlayer3 = playerRepository.findByIdWithFullDetails(player3.getId()).orElseThrow();

        var stats1 = updatedPlayer1.getSeasonStats().stream()
                .filter(s -> s.getSeasonYear() == TestSeasons.CURRENT)
                .findFirst().orElseThrow();
        var stats3 = updatedPlayer3.getSeasonStats().stream()
                .filter(s -> s.getSeasonYear() == TestSeasons.CURRENT)
                .findFirst().orElseThrow();

        assertThat(stats1.getGoals()).isEqualTo((short) 2);
        assertThat(stats3.getGoals()).isEqualTo((short) 3);
    }

    @Test
    void shouldReturnCaptainStatsWithMatchHistory() {
        CreateMatchRequest request = new CreateMatchRequest();
        request.setMatchDate(LocalDate.of(TestSeasons.CURRENT, 8, 25));
        request.setSeasonYear((short) TestSeasons.CURRENT);
        request.setCaptainAId(captainA.getId());
        request.setCaptainBId(captainB.getId());
        request.setScoreA((short) 3);
        request.setScoreB((short) 1);
        request.setTeamAPlayerIds(List.of(captainA.getId(), player1.getId()));
        request.setTeamBPlayerIds(List.of(captainB.getId(), player2.getId()));
        request.setGoalScorers(List.of());

        matchService.createMatch(request);

        List<com.mnfmanager.match.CaptainStatsResponse> stats = matchService.getCaptainStats(TestSeasons.CURRENT);

        com.mnfmanager.match.CaptainStatsResponse captainAStats = stats.stream()
                .filter(s -> s.getPlayerId().equals(captainA.getId()))
                .findFirst()
                .orElseThrow();

        assertThat(captainAStats.getMatchHistory()).hasSize(1);
        assertThat(captainAStats.getMatchHistory().get(0).getResult()).isEqualTo("WIN");
        assertThat(captainAStats.getMatchHistory().get(0).getOpponentName()).isEqualTo("Captain B");
        assertThat(captainAStats.getMatchHistory().get(0).getScoreFor()).isEqualTo(3);
        assertThat(captainAStats.getMatchHistory().get(0).getScoreAgainst()).isEqualTo(1);
    }

    @Test
    void shouldExcludeExhibitionMatchesFromCaptainStats() {
        CreateMatchRequest competitive = new CreateMatchRequest();
        competitive.setMatchDate(LocalDate.of(TestSeasons.CURRENT, 8, 25));
        competitive.setSeasonYear((short) TestSeasons.CURRENT);
        competitive.setCaptainAId(captainA.getId());
        competitive.setCaptainBId(captainB.getId());
        competitive.setScoreA((short) 3);
        competitive.setScoreB((short) 1);
        competitive.setTeamAPlayerIds(List.of(captainA.getId()));
        competitive.setTeamBPlayerIds(List.of(captainB.getId()));
        competitive.setGoalScorers(List.of());

        CreateMatchRequest exhibition = new CreateMatchRequest();
        exhibition.setMatchDate(LocalDate.of(TestSeasons.CURRENT, 9, 1));
        exhibition.setSeasonYear((short) TestSeasons.CURRENT);
        exhibition.setIsExhibition(true);
        exhibition.setCaptainAId(captainA.getId());
        exhibition.setCaptainBId(captainB.getId());
        exhibition.setScoreA((short) 0);
        exhibition.setScoreB((short) 5);
        exhibition.setTeamAPlayerIds(List.of(captainA.getId()));
        exhibition.setTeamBPlayerIds(List.of(captainB.getId()));
        exhibition.setGoalScorers(List.of());

        matchService.createMatch(competitive);
        matchService.createMatch(exhibition);

        CaptainStatsResponse captainAStats = matchService.getCaptainStats(TestSeasons.CURRENT).stream()
                .filter(s -> s.getPlayerId().equals(captainA.getId()))
                .findFirst()
                .orElseThrow();

        assertThat(captainAStats.getMatchesCaptained()).isEqualTo(1);
        assertThat(captainAStats.getWins()).isEqualTo(1);
        assertThat(captainAStats.getLosses()).isZero();
        assertThat(captainAStats.getMatchHistory()).hasSize(1);
        assertThat(captainAStats.getPointsPercentage()).isEqualTo(100.0);
    }

    @Test
    void shouldNotCountOwnGoalInPlayerStats() {
        CreateMatchRequest request = new CreateMatchRequest();
        request.setMatchDate(LocalDate.of(TestSeasons.CURRENT, 8, 25));
        request.setSeasonYear((short) TestSeasons.CURRENT);
        request.setCaptainAId(captainA.getId());
        request.setCaptainBId(captainB.getId());
        request.setScoreA((short) 1);
        request.setScoreB((short) 0);
        request.setDurationMins((short) 60);
        request.setTeamAPlayerIds(List.of(captainA.getId()));
        request.setTeamBPlayerIds(List.of(captainB.getId(), player1.getId()));

        CreateMatchRequest.GoalScorerRequest og = new CreateMatchRequest.GoalScorerRequest();
        og.setPlayerId(player1.getId());
        og.setGoals((short) 1);
        og.setTeam('B');
        og.setIsOwnGoal(true);
        request.setGoalScorers(List.of(og));

        matchService.createMatch(request);

        Player updated = playerRepository.findByIdWithFullDetails(player1.getId()).orElseThrow();
        var stats = updated.getSeasonStats().stream()
                .filter(s -> s.getSeasonYear() == TestSeasons.CURRENT)
                .findFirst()
                .orElseThrow();

        assertThat(stats.getGoals()).isEqualTo((short) 0);
    }

    @Test
    void shouldNotUpdateStatsForExhibitionMatch() {
        CreateMatchRequest request = new CreateMatchRequest();
        request.setMatchDate(LocalDate.of(TestSeasons.CURRENT, 8, 25));
        request.setSeasonYear((short) TestSeasons.CURRENT);
        request.setCaptainAId(captainA.getId());
        request.setCaptainBId(captainB.getId());
        request.setScoreA((short) 5);
        request.setScoreB((short) 0);
        request.setDurationMins((short) 60);
        request.setIsExhibition(true);
        request.setTeamAPlayerIds(List.of(captainA.getId(), player1.getId()));
        request.setTeamBPlayerIds(List.of(captainB.getId()));
        request.setGoalScorers(List.of());

        matchService.createMatch(request);

        Player updated = playerRepository.findByIdWithFullDetails(player1.getId()).orElseThrow();
        assertThat(updated.getSeasonStats()).isEmpty();
    }

    @Test
    void shouldUpdateMatchAndRecalculateStats() {
        CreateMatchRequest request = new CreateMatchRequest();
        request.setMatchDate(LocalDate.of(TestSeasons.CURRENT, 8, 25));
        request.setSeasonYear((short) TestSeasons.CURRENT);
        request.setCaptainAId(captainA.getId());
        request.setCaptainBId(captainB.getId());
        request.setScoreA((short) 3);
        request.setScoreB((short) 1);
        request.setDurationMins((short) 60);
        request.setTeamAPlayerIds(List.of(captainA.getId(), player1.getId()));
        request.setTeamBPlayerIds(List.of(captainB.getId(), player2.getId()));
        request.setGoalScorers(List.of());

        Match saved = matchService.createMatch(request);

        // Update to a draw
        CreateMatchRequest updateRequest = new CreateMatchRequest();
        updateRequest.setMatchDate(LocalDate.of(TestSeasons.CURRENT, 8, 25));
        updateRequest.setSeasonYear((short) TestSeasons.CURRENT);
        updateRequest.setCaptainAId(captainA.getId());
        updateRequest.setCaptainBId(captainB.getId());
        updateRequest.setScoreA((short) 2);
        updateRequest.setScoreB((short) 2);
        updateRequest.setDurationMins((short) 60);
        updateRequest.setTeamAPlayerIds(List.of(captainA.getId(), player1.getId()));
        updateRequest.setTeamBPlayerIds(List.of(captainB.getId(), player2.getId()));
        updateRequest.setGoalScorers(List.of());

        matchService.updateMatch(saved.getId(), updateRequest);

        Player updatedPlayer1 = playerRepository.findByIdWithFullDetails(player1.getId()).orElseThrow();
        var stats = updatedPlayer1.getSeasonStats().stream()
                .filter(s -> s.getSeasonYear() == TestSeasons.CURRENT)
                .findFirst()
                .orElseThrow();

        assertThat(stats.getWins()).isEqualTo((short) 0);
        assertThat(stats.getDraws()).isEqualTo((short) 1);
        assertThat(stats.getLosses()).isEqualTo((short) 0);
    }

    @Test
    void recordingAMatchReactivatesInactivePlayers() {
        player1.setActive(false);
        playerRepository.saveAndFlush(player1);

        CreateMatchRequest request = new CreateMatchRequest();
        request.setMatchDate(LocalDate.now());
        request.setSeasonYear((short) TestSeasons.CURRENT);
        request.setCaptainAId(captainA.getId());
        request.setCaptainBId(captainB.getId());
        request.setScoreA((short) 1);
        request.setScoreB((short) 0);
        request.setTeamAPlayerIds(List.of(captainA.getId(), player1.getId()));
        request.setTeamBPlayerIds(List.of(captainB.getId()));
        request.setGoalScorers(List.of());
        matchService.createMatch(request);

        assertThat(playerRepository.findById(player1.getId()).orElseThrow().getActive()).isTrue();
    }

}