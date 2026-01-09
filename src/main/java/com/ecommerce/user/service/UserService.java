package com.ecommerce.user.service;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.user.dto.UserDto;
import com.ecommerce.user.entity.Address;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.repository.AddressRepository;
import com.ecommerce.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

        private final UserRepository userRepository;
        private final AddressRepository addressRepository;

        public UserService(UserRepository userRepository, AddressRepository addressRepository) {
                this.userRepository = userRepository;
                this.addressRepository = addressRepository;
        }

        public UserDto.UserProfileResponse getUserProfile(String mobileNumber) {
                User user = userRepository.findByMobileNumber(mobileNumber)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                return UserDto.UserProfileResponse.builder()
                                .id(user.getId())
                                .name(user.getName())
                                .mobileNumber(user.getMobileNumber())
                                .role(user.getRole().name())
                                .createdAt(user.getCreatedAt())
                                .build();
        }

        public void addAddress(String mobileNumber, UserDto.AddressRequest request) {
                User user = userRepository.findByMobileNumber(mobileNumber)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                Address address = Address.builder()
                                .user(user)
                                .addressLine1(request.getAddressLine1())
                                .addressLine2(request.getAddressLine2())
                                .city(request.getCity())
                                .state(request.getState())
                                .postalCode(request.getPostalCode())
                                .country(request.getCountry())
                                .isDefault(request.isDefault())
                                .latitude(request.getLatitude())
                                .longitude(request.getLongitude())
                                .build();

                addressRepository.save(address);
        }

        public List<UserDto.AddressResponse> getUserAddresses(String mobileNumber) {
                User user = userRepository.findByMobileNumber(mobileNumber)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                return addressRepository.findByUserId(user.getId()).stream()
                                .map(this::mapToAddressResponse)
                                .collect(Collectors.toList());
        }

        private UserDto.AddressResponse mapToAddressResponse(Address address) {
                return UserDto.AddressResponse.builder()
                                .id(address.getId())
                                .addressLine1(address.getAddressLine1())
                                .addressLine2(address.getAddressLine2())
                                .city(address.getCity())
                                .state(address.getState())
                                .postalCode(address.getPostalCode())
                                .country(address.getCountry())
                                .isDefault(address.isDefault())
                                .latitude(address.getLatitude())
                                .longitude(address.getLongitude())
                                .build();
        }
}
