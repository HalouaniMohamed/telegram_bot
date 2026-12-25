package fr.ensim.interop.introrest.weather;

public class CityNotFoundException extends RuntimeException {

	public CityNotFoundException(String city) {
		super("Je ne connais pas la ville « " + city + " ».");
	}
}
