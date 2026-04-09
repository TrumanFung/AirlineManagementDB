-- optimize queries that join flight
CREATE INDEX idx_flightnumber ON Flight(FlightNumber);
-- optimize joins like schedule join flight or filters like where flightnumber = A123
CREATE INDEX idx_schedule_flightnumber ON Schedule(FlightNumber);
CREATE INDEX idx_flightinstance_flightnumber ON FlightInstance(FlightNumber);

-- optimize search or join on specific customer
CREATE INDEX idx_customer_id ON Customer(CustomerID);
-- optimize search or join involving reservations and customer/flightinstance
CREATE INDEX idx_reservation_customer_id ON Reservation(CustomerID);
CREATE INDEX idx_reservation_flightinstance_id ON Reservation(FlightInstanceID);

-- optimize joins involving plane
CREATE INDEX idx_plane_id ON Plane(PlaneID);
-- optimize queries searching plane repair or maintenancerequest
CREATE INDEX idx_repair_plane_id ON Repair(PlaneID);
CREATE INDEX idx_maintenancerequest_plane_id ON MaintenanceRequest(PlaneID);

-- optimize search for maintenancerequest by specific pilot
CREATE INDEX idx_pilot_id ON Pilot(PilotID);
CREATE INDEX idx_maintenancerequest_pilot_id ON MaintenanceRequest(PilotID);

-- optimize search for flightinstance on specific date
CREATE INDEX idx_flightinstance_date ON FlightInstance(FlightDate);