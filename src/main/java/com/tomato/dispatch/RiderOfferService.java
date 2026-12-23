package com.tomato.dispatch;

import com.tomato.common.exception.BadRequestException;
import com.tomato.common.exception.NotFoundException;
import com.tomato.order.Order;
import com.tomato.order.OrderService;
import com.tomato.order.OrderStatus;
import com.tomato.rider.Rider;
import com.tomato.rider.RiderRepository;
import com.tomato.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class RiderOfferService {

    private final RiderOfferRepository riderOfferRepository;
    private final RiderAssignmentRepository riderAssignmentRepository;
    private final RiderRepository riderRepository;
    private final OrderService orderService;
    private final GeoDispatchService geoDispatchService;

    public RiderOfferService(RiderOfferRepository riderOfferRepository,
                             RiderAssignmentRepository riderAssignmentRepository,
                             RiderRepository riderRepository,
                             OrderService orderService,
                             GeoDispatchService geoDispatchService) {
        this.riderOfferRepository = riderOfferRepository;
        this.riderAssignmentRepository = riderAssignmentRepository;
        this.riderRepository = riderRepository;
        this.orderService = orderService;
        this.geoDispatchService = geoDispatchService;
    }

    @Transactional(readOnly = true)
    public RiderOffer getPendingOffer(User user) {
        Rider rider = getRider(user);
        return riderOfferRepository
                .findByOrderAndOfferStatus(null, OfferStatus.PENDING)
                .orElseThrow(() -> new NotFoundException("No pending offer"));
    }

    @Transactional
    public void acceptOffer(UUID offerId, User user) {
        Rider rider = getRider(user);
        RiderOffer offer = riderOfferRepository.findByIdAndRider(offerId, rider)
                .orElseThrow(() -> new NotFoundException("Offer not found"));

        if (offer.getOfferStatus() != OfferStatus.PENDING) {
            throw new BadRequestException("Offer is no longer pending");
        }
        if (offer.getExpiresAt().isBefore(LocalDateTime.now())) {
            offer.setOfferStatus(OfferStatus.EXPIRED);
            throw new BadRequestException("Offer has expired");
        }

        // Pessimistic lock on rider to prevent double assignment
        Rider lockedRider = riderRepository.findByIdForUpdate(rider.getId())
                .orElseThrow(() -> new NotFoundException("Rider not found"));

        if (!lockedRider.hasCapacity()) {
            throw new BadRequestException("Rider is at full capacity");
        }

        offer.setOfferStatus(OfferStatus.ACCEPTED);
        lockedRider.setActiveOrderCount(lockedRider.getActiveOrderCount() + 1);

        Order order = offer.getOrder();
        order.setRider(lockedRider);
        riderAssignmentRepository.save(new RiderAssignment(order, lockedRider));
        orderService.updateStatus(order.getId(), OrderStatus.READY);
    }

    @Transactional
    public void declineOffer(UUID offerId, User user) {
        Rider rider = getRider(user);
        RiderOffer offer = riderOfferRepository.findByIdAndRider(offerId, rider)
                .orElseThrow(() -> new NotFoundException("Offer not found"));

        if (offer.getOfferStatus() != OfferStatus.PENDING) {
            throw new BadRequestException("Offer is no longer pending");
        }

        offer.setOfferStatus(OfferStatus.DECLINED);
        geoDispatchService.dispatch(offer.getOrder().getId());
    }

    private Rider getRider(User user) {
        return riderRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NotFoundException("Rider profile not found"));
    }
}
