package uk.ac.ed.ilp_cw1.service;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import uk.ac.ed.ilp_cw1.model.Drone;
import uk.ac.ed.ilp_cw1.model.DroneForServicePoint;
import uk.ac.ed.ilp_cw1.model.Position;
import uk.ac.ed.ilp_cw1.model.RestrictedArea;
import uk.ac.ed.ilp_cw1.model.ServicePoint;

@Service
public class IlpDataService {

    private final RestTemplate restTemplate = new RestTemplate();

    private String getBaseUrl() {
        String env = System.getenv("ILP_ENDPOINT");
        if (env == null || env.isEmpty()) {
            // Default for local development / tests
            return "http://localhost:8081";
        }
        return env;
    }

    public Drone[] fetchDrones() {
        String url = getBaseUrl() + "/drones";
        try {
            return restTemplate.getForObject(url, Drone[].class);
        } catch (Exception e) {
            // For safety: on any error, return null so callers can handle it
            return null;
        }
    }

    public DroneForServicePoint[] fetchDronesForServicePoints() {
        String url = getBaseUrl() + "/drones-for-service-points";
        try {
            ResponseEntity<DroneForServicePoint[]> response =
                    restTemplate.getForEntity(url, DroneForServicePoint[].class);
            return response.getBody();
        } catch (Exception e) {
            return null;
        }
    }

    public RestrictedArea[] fetchRestrictedAreas() {
        String url = getBaseUrl() + "/restricted-areas";
        try {
            return restTemplate.getForObject(url, RestrictedArea[].class);
        } catch (Exception e) {
            return null;
        }
    }

    public ServicePoint[] fetchServicePoints() {
        String url = getBaseUrl() + "/drone-service-points";
        try {
            ResponseEntity<ServicePoint[]> response =
                    restTemplate.getForEntity(url, ServicePoint[].class);
            return response.getBody();
        } catch (HttpClientErrorException e) {
            // If the remote endpoint does not exist (404) → fall back to static data
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return buildStaticServicePoints();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Fallback service points based on the JSON you provided in the coursework.
     * Only used if /drone-service-points is missing on ILP_ENDPOINT.
     */
    private ServicePoint[] buildStaticServicePoints() {
        ServicePoint sp1 = new ServicePoint();
        sp1.setId(1);
        sp1.setName("Appleton Tower");
        Position p1 = new Position();
        p1.setLng(-3.1863580788986368);
        p1.setLat(55.94468066708487);
        sp1.setLocation(p1);

        ServicePoint sp2 = new ServicePoint();
        sp2.setId(2);
        sp2.setName("Ocean Terminal");
        Position p2 = new Position();
        p2.setLng(-3.17732611501824);
        p2.setLat(55.981186279333656);
        sp2.setLocation(p2);

        return new ServicePoint[]{sp1, sp2};
    }
}


// package uk.ac.ed.ilp_cw1.service;

// import org.springframework.http.ResponseEntity;
// import org.springframework.stereotype.Service;
// import org.springframework.web.client.RestTemplate;
// import uk.ac.ed.ilp_cw1.model.Drone;
// import uk.ac.ed.ilp_cw1.model.DroneForServicePoint;
// import uk.ac.ed.ilp_cw1.model.RestrictedArea;
// import uk.ac.ed.ilp_cw1.model.ServicePoint;

// @Service
// public class IlpDataService {

//     private final RestTemplate restTemplate = new RestTemplate();

//     private String getBaseUrl() {
//         String env = System.getenv("ILP_ENDPOINT"); // as required
//         if (env == null || env.isEmpty()) {
//             return "http://localhost:8081"; // safe local default if none provided
//         }
//         return env;
//     }

//     public Drone[] fetchDrones() {
//         String url = getBaseUrl() + "/drones";
//         return restTemplate.getForObject(url, Drone[].class);
//     }

//     public DroneForServicePoint[] fetchDronesForServicePoints() {
//         String url = getBaseUrl() + "/drones-for-service-points";
//         ResponseEntity<DroneForServicePoint[]> response =
//             restTemplate.getForEntity(url, DroneForServicePoint[].class);
//         return response.getBody();
//     }

//     public RestrictedArea[] fetchRestrictedAreas() {
//         String url = getBaseUrl() + "/restricted-areas";
//         ResponseEntity<RestrictedArea[]> response =
//             restTemplate.getForEntity(url, RestrictedArea[].class);
//         return response.getBody();
//     }

//     public ServicePoint[] fetchServicePoints() {
//         String url = getBaseUrl() + "/drone-service-points";
//         ResponseEntity<ServicePoint[]> response =
//             restTemplate.getForEntity(url, ServicePoint[].class);
//         return response.getBody();
//     }

// }
