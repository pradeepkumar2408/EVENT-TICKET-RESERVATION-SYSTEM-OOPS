package com.wipro.etr.service;

import java.util.ArrayList;
import java.util.Random;

import com.wipro.etr.entity.Booking;
import com.wipro.etr.entity.Event;
import com.wipro.etr.entity.User;
import com.wipro.etr.util.BookingNotFoundException;
import com.wipro.etr.util.BookingOperationException;
import com.wipro.etr.util.EventFullException;
import com.wipro.etr.util.EventNotFoundException;
import com.wipro.etr.util.InvalidUserException;

public class BookingService {

	private ArrayList<User> user;
	private ArrayList<Event> events;
	private ArrayList<Booking> booking;

	public BookingService(ArrayList<User> user, ArrayList<Event> events, ArrayList<Booking> booking) {
		super();
		this.user = user;
		this.events = events;
		this.booking = booking;
	}
	
	
	public boolean validateUser(String userId) throws InvalidUserException{
		for(User i : user) {
			if(i.getUserId().equals(userId))
				return true;
		}
		throw new InvalidUserException();
	}
	
	public Event findEvent(String eventId) throws EventNotFoundException {
		for(Event i : events) {
			if(i.getEventId().equals(eventId)) {
				return i;
			}
		}
		throw new EventNotFoundException();
	}
	public double calculateFare(Event event, int seats) throws EventFullException {
		if(event.getAvailableSeats()>=seats) {
			return event.getTicketPrice()*seats;
		}
		throw new EventFullException();
	}
	
	public Booking bookTicket(String userId, String eventId, int seats) throws Exception{
		if(seats<=0) {
			throw new BookingOperationException();
		}
		validateUser(userId);
		Event event = findEvent(eventId);
		double fare = 0.0;
				if(event.getAvailableSeats() >= seats) {
					fare = calculateFare(event,seats);
					event.setAvailableSeats(event.getAvailableSeats() - seats);
				}else {
					throw new EventFullException();
				}
		Random random = new Random();
		Booking book = new Booking(String.valueOf(random.nextInt(100) + 100),userId, eventId, seats,fare);
		booking.add(book);
		return book;
	}
	
	public void cancelBooking(String bookingId) throws BookingNotFoundException{
		Booking bk=null;
		for(Booking i : booking) {
			if(i.getBookingId().equals(bookingId)) {
				bk=i;
				for(Event e : events) {
					if(e.getEventId().equals(i.getEventId())) {
						e.setAvailableSeats(e.getAvailableSeats() + i.getSeatsBooked());
					}
				}
			}
		}
		if(bk!=null) {
			booking.remove(bk);
		}
		else {
		throw new BookingNotFoundException();
		}
	}
	
	public void printUserBookings(String userId) {
		for(Booking i : booking) {
			if(i.getUserId().equals(userId)) {
				for(Event e : events) {
					if(e.getEventId().equals(i.getEventId())) {
						System.out.println("Event Name : "+ e.getEventName());
						System.out.println("Event Date : "+ e.getEventDate());
					}
				}
				System.out.println("Seats Booked : "+ i.getSeatsBooked());
				System.out.println("Total Fare : "+ i.getTotalFare());
			}
		}
	}
}
