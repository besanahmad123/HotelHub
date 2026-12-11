package edu.najah.command;

public interface BookingCommand {

    void execute();

    void undo();

    String getDescription();
}