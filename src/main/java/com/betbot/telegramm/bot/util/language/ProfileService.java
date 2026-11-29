//package com.betbot.telegramm.bot.util.language;
//
//import com.betbot.model.Bet;
//import com.betbot.model.enums.StatusBet;
//import com.betbot.model.repository.BetRepository;
//import com.betbot.model.repository.UserSessionRepository;
//import com.betbot.services.UserSessionService;
//import org.springframework.context.MessageSource;
//import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
//
//import java.util.List;
//
//public class ProfileService {
//    private final UserSessionService userSessionService;
//    private final BetRepository betRepository;
//    private final UserSessionRepository userSessionRepository;
//
//    public ProfileService(UserSessionService userSessionService, MessageSource messageSource, BetRepository betRepository, UserSessionRepository userSessionRepository) {
//        this.userSessionService = userSessionService;
//        this.betRepository = betRepository;
//        this.userSessionRepository = userSessionRepository;
//    }
//
//    public int getBalnce(Long chatId){
//        return userSessionService.getBalance(chatId);
//    }
//
//    public List<Bet> getActiveBets(Long chatId){
//        return betRepository.getGetAllActiveBetsById(chatId);
//    }
//
//    public List<Bet> getAllBets(Long chatId){
//        return betRepository.getAllBetsById(chatId,  StatusBet.PENDING);
//    }
//
//
//
//
//}
