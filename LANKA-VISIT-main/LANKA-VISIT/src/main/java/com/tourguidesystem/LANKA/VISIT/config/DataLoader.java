package com.tourguidesystem.LANKA.VISIT.config;

import com.tourguidesystem.LANKA.VISIT.model.Role;
import com.tourguidesystem.LANKA.VISIT.model.UserAccount;
import com.tourguidesystem.LANKA.VISIT.model.Place;
import com.tourguidesystem.LANKA.VISIT.model.Guide;
import com.tourguidesystem.LANKA.VISIT.model.Accommodation;
import com.tourguidesystem.LANKA.VISIT.repository.RoleRepository;
import com.tourguidesystem.LANKA.VISIT.repository.UserAccountRepository;
import com.tourguidesystem.LANKA.VISIT.repository.PlaceRepository;
import com.tourguidesystem.LANKA.VISIT.repository.GuideRepository;
import com.tourguidesystem.LANKA.VISIT.repository.AccommodationRepository;
import com.tourguidesystem.LANKA.VISIT.service.BookingMigrationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner initData(RoleRepository roleRepository,
                               UserAccountRepository userRepository,
                               PlaceRepository placeRepository,
                               GuideRepository guideRepository,
                               AccommodationRepository accommodationRepository,
                               PasswordEncoder passwordEncoder,
                               BookingMigrationService bookingMigrationService) {
        return args -> {
            // Initialize roles
            Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> {
                Role r = new Role();
                r.setName("ROLE_ADMIN");
                return roleRepository.save(r);
            });
            
            roleRepository.findByName("ROLE_USER").orElseGet(() -> {
                Role r = new Role();
                r.setName("ROLE_USER");
                return roleRepository.save(r);
            });

            // Create admin user if it doesn't exist
            if (!userRepository.existsByEmail("admin@lankavisit.lk")) {
                UserAccount admin = new UserAccount();
                admin.setFullName("Administrator");
                admin.setEmail("admin@lankavisit.lk");
                admin.setPasswordHash(passwordEncoder.encode("Admin@12345"));
                admin.setRoles(Set.of(adminRole));
                userRepository.save(admin);
            }

            // Add sample places if none exist
            if (placeRepository.count() == 0) {
                // Sigiriya
                Place sigiriya = new Place();
                sigiriya.setName("Sigiriya Rock Fortress");
                sigiriya.setLocation("Sigiriya");
                sigiriya.setDistrict("Matale");
                sigiriya.setType("Cultural");
                sigiriya.setRating(5);
                sigiriya.setTimings("7:00 AM - 7:00 PM");
                sigiriya.setPrice(5000.0);
                sigiriya.setDescription("An ancient fortress built by King Kasyapa, known for its massive rock structure and historical significance.");
                sigiriya.setHighlights("• Ancient frescoes\n• Lion's Gate\n• Water gardens\n• UNESCO World Heritage Site");
                sigiriya.setImageUrl("https://images.unsplash.com/photo-1578662996442-48f60103fc96?w=400");
                placeRepository.save(sigiriya);

                // Temple of the Sacred Tooth Relic
                Place toothTemple = new Place();
                toothTemple.setName("Temple of the Sacred Tooth Relic");
                toothTemple.setLocation("Kandy");
                toothTemple.setDistrict("Kandy");
                toothTemple.setType("Cultural");
                toothTemple.setRating(5);
                toothTemple.setTimings("5:30 AM - 8:00 PM");
                toothTemple.setPrice(2000.0);
                toothTemple.setDescription("A UNESCO site housing Buddha's tooth, a key spiritual landmark.");
                toothTemple.setHighlights("• Sacred tooth relic\n• Traditional architecture\n• Cultural ceremonies\n• UNESCO World Heritage Site");
                toothTemple.setImageUrl("https://images.unsplash.com/photo-1587474260584-136574528ed5?w=400");
                placeRepository.save(toothTemple);

                // Yala National Park
                Place yala = new Place();
                yala.setName("Yala National Park");
                yala.setLocation("Hambantota");
                yala.setDistrict("Hambantota");
                yala.setType("Adventure");
                yala.setRating(5);
                yala.setTimings("6:00 AM - 6:00 PM");
                yala.setPrice(8000.0);
                yala.setDescription("Famous for leopard sightings and diverse wildlife, located along the Indian Ocean.");
                yala.setHighlights("• Leopard sightings\n• Elephant herds\n• Bird watching\n• Safari experience");
                yala.setImageUrl("https://images.unsplash.com/photo-1578662996442-48f60103fc96?w=400");
                placeRepository.save(yala);

                // Galle Fort
                Place galleFort = new Place();
                galleFort.setName("Galle Fort");
                galleFort.setLocation("Galle");
                galleFort.setDistrict("Galle");
                galleFort.setType("Cultural");
                galleFort.setRating(5);
                galleFort.setTimings("24 Hours");
                galleFort.setPrice(0.0);
                galleFort.setDescription("A UNESCO site blending European and South Asian architecture.");
                galleFort.setHighlights("• Colonial architecture\n• Lighthouse\n• Museums\n• UNESCO World Heritage Site");
                galleFort.setImageUrl("https://images.unsplash.com/photo-1578662996442-48f60103fc96?w=400");
                placeRepository.save(galleFort);

                // Ella Rock
                Place ellaRock = new Place();
                ellaRock.setName("Ella Rock");
                ellaRock.setLocation("Ella");
                ellaRock.setDistrict("Badulla");
                ellaRock.setType("Adventure");
                ellaRock.setRating(5);
                ellaRock.setTimings("6:00 AM - 5:00 PM");
                ellaRock.setPrice(0.0);
                ellaRock.setDescription("A popular hiking destination with stunning views.");
                ellaRock.setHighlights("• Hiking trail\n• Panoramic views\n• Tea plantations\n• Nine Arch Bridge nearby");
                ellaRock.setImageUrl("https://images.unsplash.com/photo-1578662996442-48f60103fc96?w=400");
                placeRepository.save(ellaRock);

                // Mirissa Beach
                Place mirissa = new Place();
                mirissa.setName("Mirissa Beach");
                mirissa.setLocation("Mirissa");
                mirissa.setDistrict("Matara");
                mirissa.setType("Beaches");
                mirissa.setRating(5);
                mirissa.setTimings("24 Hours");
                mirissa.setPrice(0.0);
                mirissa.setDescription("A vibrant beach known for seafood and sunsets.");
                mirissa.setHighlights("• Whale watching\n• Surfing\n• Seafood restaurants\n• Sunset views");
                mirissa.setImageUrl("https://images.unsplash.com/photo-1578662996442-48f60103fc96?w=400");
                placeRepository.save(mirissa);
            }
            
            // Add sample guides if none exist
            long guideCount = guideRepository.count();
            System.out.println("Current guide count: " + guideCount);
            if (guideCount == 0) {
                // Guide 1: Cultural Expert
                Guide guide1 = new Guide();
                guide1.setName("Priya Fernando");
                guide1.setBio("Experienced cultural guide with 8+ years of expertise in Sri Lankan history and traditions. Passionate about sharing the rich heritage of our beautiful island.");
                guide1.setPhone("+94 77 123 4567");
                guide1.setExpertise("Cultural & Historical Tours");
                guide1.setRating(4.8);
                guide1.setReviewCount(156);
                guide1.setHourlyRate(2500.0);
                guide1.setBaseLocation("Kandy");
                guide1.setLanguages("English, Sinhala, Tamil");
                guide1.setImageUrl("https://images.unsplash.com/photo-1494790108755-2616b612b786?w=400");
                guideRepository.save(guide1);
                System.out.println("Saved guide 1: " + guide1.getName());

                // Guide 2: Wildlife Expert
                Guide guide2 = new Guide();
                guide2.setName("Rajesh Kumar");
                guide2.setBio("Wildlife enthusiast and professional safari guide with extensive knowledge of Sri Lankan fauna. Specializes in bird watching and leopard tracking.");
                guide2.setPhone("+94 71 987 6543");
                guide2.setExpertise("Wildlife & Nature Tours");
                guide2.setRating(4.9);
                guide2.setReviewCount(203);
                guide2.setHourlyRate(3000.0);
                guide2.setBaseLocation("Hambantota");
                guide2.setLanguages("English, Tamil, Hindi");
                guide2.setImageUrl("https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400");
                guideRepository.save(guide2);
                System.out.println("Saved guide 2: " + guide2.getName());

                // Guide 3: Adventure Specialist
                Guide guide3 = new Guide();
                guide3.setName("Saman Perera");
                guide3.setBio("Adventure sports specialist and hiking guide. Certified in mountain safety and first aid. Expert in Ella region trekking and outdoor activities.");
                guide3.setPhone("+94 76 555 1234");
                guide3.setExpertise("Adventure & Trekking Tours");
                guide3.setRating(4.7);
                guide3.setReviewCount(89);
                guide3.setHourlyRate(2200.0);
                guide3.setBaseLocation("Ella");
                guide3.setLanguages("English, Sinhala");
                guide3.setImageUrl("https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=400");
                guideRepository.save(guide3);
                System.out.println("Saved guide 3: " + guide3.getName());

                // Guide 4: Beach & Coastal Expert
                Guide guide4 = new Guide();
                guide4.setName("Nimali Silva");
                guide4.setBio("Coastal region specialist with deep knowledge of southern beaches, marine life, and water activities. Certified diving instructor.");
                guide4.setPhone("+94 77 888 9999");
                guide4.setExpertise("Beach & Marine Tours");
                guide4.setRating(4.6);
                guide4.setReviewCount(134);
                guide4.setHourlyRate(2800.0);
                guide4.setBaseLocation("Galle");
                guide4.setLanguages("English, Sinhala, French");
                guide4.setImageUrl("https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=400");
                guideRepository.save(guide4);
                System.out.println("Saved guide 4: " + guide4.getName());
            }
            
            // Add sample accommodations if none exist
            long accommodationCount = accommodationRepository.count();
            System.out.println("Current accommodation count: " + accommodationCount);
            if (accommodationCount == 0) {
                // Accommodation 1: Luxury Hotel
                Accommodation acc1 = new Accommodation();
                acc1.setName("Grand Oriental Hotel");
                acc1.setAddress("York Street, Colombo 01");
                acc1.setPhone("+94 11 232 0320");
                acc1.setType("Hotel");
                acc1.setPricePerNight(15000.0);
                acc1.setImageUrl("https://images.unsplash.com/photo-1566073771259-6a8506099945?w=400");
                acc1.setDescription("Historic luxury hotel in the heart of Colombo with colonial architecture and modern amenities.");
                accommodationRepository.save(acc1);
                System.out.println("Saved accommodation 1: " + acc1.getName());

                // Accommodation 2: Beach Resort
                Accommodation acc2 = new Accommodation();
                acc2.setName("Cinnamon Bey Beruwala");
                acc2.setAddress("Beruwala, Kalutara");
                acc2.setPhone("+94 34 227 0000");
                acc2.setType("Resort");
                acc2.setPricePerNight(25000.0);
                acc2.setImageUrl("https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=400");
                acc2.setDescription("Beachfront resort with stunning ocean views, spa services, and water sports activities.");
                accommodationRepository.save(acc2);
                System.out.println("Saved accommodation 2: " + acc2.getName());

                // Accommodation 3: Guesthouse
                Accommodation acc3 = new Accommodation();
                acc3.setName("Kandy City Guesthouse");
                acc3.setAddress("Peradeniya Road, Kandy");
                acc3.setPhone("+94 81 223 4567");
                acc3.setType("Guesthouse");
                acc3.setPricePerNight(5000.0);
                acc3.setImageUrl("https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=400");
                acc3.setDescription("Cozy guesthouse near the Temple of the Sacred Tooth Relic with friendly local hospitality.");
                accommodationRepository.save(acc3);
                System.out.println("Saved accommodation 3: " + acc3.getName());

                // Accommodation 4: Villa
                Accommodation acc4 = new Accommodation();
                acc4.setName("Ella Rock Villa");
                acc4.setAddress("Ella, Badulla");
                acc4.setPhone("+94 57 222 3456");
                acc4.setType("Villa");
                acc4.setPricePerNight(12000.0);
                acc4.setImageUrl("https://images.unsplash.com/photo-1578662996442-48f60103fc96?w=400");
                acc4.setDescription("Private villa with mountain views, perfect for hiking enthusiasts and nature lovers.");
                accommodationRepository.save(acc4);
                System.out.println("Saved accommodation 4: " + acc4.getName());
            }
            
            // Run booking migration to update existing records with user names
            try {
                bookingMigrationService.updateExistingBookingsWithUserName();
            } catch (Exception e) {
                System.out.println("Migration completed or no existing bookings to migrate: " + e.getMessage());
            }
        };
    }
}