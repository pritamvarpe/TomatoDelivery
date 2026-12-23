package com.tomato.dispatch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class OfferExpiryScheduler {

    private static final Logger log = LoggerFactory.getLogger(OfferExpiryScheduler.class);

    private final RiderOfferRepository riderOfferRepository;
    private final GeoDispatchService geoDispatchService;

    public OfferExpiryScheduler(RiderOfferRepository riderOfferRepository,
                                GeoDispatchService geoDispatchService) {
        this.riderOfferRepository = riderOfferRepository;
        this.geoDispatchService = geoDispatchService;
    }

    @Scheduled(fixedDelay = 10000)
    @Transactional
    public void expireAndRetry() {
        List<RiderOffer> expired = riderOfferRepository.findExpiredOffers(LocalDateTime.now());
        if (expired.isEmpty()) return;

        log.info("Expiring {} offer(s)", expired.size());
        expired.forEach(offer -> {
            offer.setOfferStatus(OfferStatus.EXPIRED);
            geoDispatchService.dispatch(offer.getOrder().getId());
        });
    }
}
