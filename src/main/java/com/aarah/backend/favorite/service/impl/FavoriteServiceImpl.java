package com.aarah.backend.favorite.service.impl;

import com.aarah.backend.exception.BadRequestException;
import com.aarah.backend.exception.ResourceNotFoundException;
import com.aarah.backend.favorite.dto.FavoriteRequest;
import com.aarah.backend.favorite.dto.FavoriteResponse;
import com.aarah.backend.favorite.dto.WishlistItemResponse;
import com.aarah.backend.favorite.entity.Favorite;
import com.aarah.backend.favorite.repository.FavoriteRepository;
import com.aarah.backend.favorite.service.FavoriteService;
import com.aarah.backend.product.repository.ProductRepository;
import com.aarah.backend.user.entity.User;
import com.aarah.backend.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * One row per user+product.
 */
@Service
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public FavoriteServiceImpl(FavoriteRepository favoriteRepository,
                               UserRepository userRepository,
                               ProductRepository productRepository) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public FavoriteResponse add(Long authenticatedUserId, FavoriteRequest request) {
        User user = userRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        var product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (favoriteRepository.existsByUser_IdAndProduct_Id(user.getId(), product.getId())) {
            throw new BadRequestException("Already in favorites");
        }
        Favorite f = new Favorite();
        f.setUser(user);
        f.setProduct(product);
        return new FavoriteResponse(favoriteRepository.save(f).getId());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public java.util.List<WishlistItemResponse> listByUser(Long userId) {
        return favoriteRepository.findByUser_IdOrderByIdDesc(userId)
                .stream()
                .map(f -> new WishlistItemResponse(
                        f.getId(),
                        f.getProduct().getId(),
                        f.getProduct().getName(),
                        f.getProduct().getSlug()
                ))
                .toList();
    }
}
