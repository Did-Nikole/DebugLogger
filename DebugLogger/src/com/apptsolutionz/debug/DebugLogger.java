package com.apptsolutionz.debug;

import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;

/**
 * A safe Singleton logger class for debugging and error reporting. - Defaults
 * to using System.out and System.err. - Supports formatted messages with
 * variable arguments and log levels (INFO, WARNING, SEVERE). - Allows dynamic
 * setting of the minimum reporting level.
 */
public class DebugLogger {

	public static enum LEVELS {
		// 1. Define constants with associated values (int and String)
		DEBUG(0, "Debug"), INFO(1, "Information"), WARN(2, "Warning"), ERROR(3, "Error"), CRITICAL(4, "Critical"),
		NONE(5, "None"),;

		// 2. Define private fields to hold the values
		private final int levelValue;
		private final String levelName;

		// 3. Define a private constructor to initialize the fields
		private LEVELS(int value, String name) {
			this.levelValue = value;
			this.levelName = name;
		}

		// 4. Define public methods to access the fields (getters)
		public int intValue() {
			return levelValue;
		}

		public String getName() {
			return levelName;
		}
	}

	// 1. Safe Singleton Instancing
	private static volatile DebugLogger instance;

	// --- Configuration Defaults ---
	private PrintStream outputStream = System.out;
	private PrintStream errorStream = System.err;
	private LEVELS reportingLevel = LEVELS.INFO; // Default to report everything from INFO up

	// Private constructor to prevent external instantiation
	private DebugLogger() {
		// Initialization logic, if any
	}

	/**
	 * Provides the global access point for the DebugLogger instance (Thread-safe
	 * Singleton).
	 * 
	 * @return The single instance of DebugLogger.
	 */
	public static DebugLogger getInstance() {
		if (instance == null) {
			synchronized (DebugLogger.class) {
				if (instance == null) {
					instance = new DebugLogger();
				}
			}
		}
		return instance;
	}

	// 2. Output Configuration Methods

	/**
	 * Sets the stream for standard output messages (INFO, WARNING). Defaults to
	 * System.out.
	 * 
	 * @param outputStream The PrintStream to use for output.
	 */
	public void setOutputStream(PrintStream outputStream) {
		this.outputStream = outputStream;
	}

	/**
	 * Sets the stream for error messages (SEVERE). Defaults to System.err.
	 * 
	 * @param errorStream The PrintStream to use for error reporting.
	 */
	public void setErrorStream(PrintStream errorStream) {
		this.errorStream = errorStream;
	}

	// 3. Level Setter

	/**
	 * Sets the minimum reporting level. Messages below this level will be
	 * suppressed.
	 * 
	 * @param level The minimum Level to report (e.g., Level.WARNING).
	 */
	public void setReportingLevel(LEVELS level) {
		this.reportingLevel = level;
	}
	
	public LEVELS getReportingLevel() {
		return this.reportingLevel;
	}

	// --- Core Logging Logic ---

	/**
	 * Internal method to process and log messages.
	 * 
	 * @param level  The log level of the message.
	 * @param format The formatting string.
	 * @param args   The parameters to be inserted into the format string.
	 */
	private void log(LEVELS level, String format, Object... args) {
		// Check if the message level is equal to or higher than the reporting level
		if (level.intValue() >= reportingLevel.intValue()) {

			// Format the message
			StackTraceElement caller = getCallerLocation();
			// String where = String.format("Class: %s, Method: %s, Line:%d",
			// caller.getClassName(), caller.getMethodName(), caller.getLineNumber());
			String where = String.format("%s.%s(%s:%d)", caller.getClassName(), caller.getMethodName(),
					caller.getFileName(), caller.getLineNumber());
			String message = String.format(format, args);
			// String logEntry = String.format("[%1$s] %2$s\n[%1$s] %3$s", level.getName(),
			// where, message);
			String logEntry = String.format("[%1$s] %2$s - %3$s\n", level.getName(), // 1$ (Level)
					where, // 2nd argument (The clickable string)
					message // 3rd argument (The message)
			);
			// Output based on level
			if (level.intValue() >= LEVELS.ERROR.intValue()) {
				errorStream.print(logEntry);
			} else {
				outputStream.print(logEntry);
			}
		}
	}

	// 4. Public Logging Methods (Convenience)

	/**
	 * Logs an INFO message.
	 * 
	 * @param format The formatting string (e.g., "Map loaded: %s").
	 * @param args   The parameters to insert into the format string.
	 */
	public void info(String format, Object... args) {
		log(LEVELS.INFO, format, args);
	}

	/**
	 * Logs a WARNING message.
	 * 
	 * @param format The formatting string.
	 * @param args   The parameters to insert into the format string.
	 */
	public void warn(String format, Object... args) {
		log(LEVELS.WARN, format, args);
	}

	/**
	 * Logs an ERROR message.
	 * 
	 * @param format The formatting string.
	 * @param args   The parameters to insert into the format string.
	 */
	public void error(String format, Object... args) {
		log(LEVELS.ERROR, format, args);
	}

	// Add TRACE/DEBUG if needed, mapping them to FINE/FINER
	public void debug(String format, Object... args) {
		log(LEVELS.DEBUG, format, args);
	}

	public void critical(String format, Object... args) {
		log(LEVELS.CRITICAL, format, args);
		// System.exit(1); //critical error dont attempt to continue
	}

	private static final List<String> IGNORED_CLASSES = Arrays.asList(DebugLogger.class.getName());

	/**
	 * Finds the StackTraceElement of the method that initiated the call.
	 */
	public static StackTraceElement getCallerLocation() {
		StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();

		// Start from index 1 to skip Thread.getStackTrace() itself
		for (int i = 1; i < stackTrace.length; i++) {
			StackTraceElement element = stackTrace[i];
			String className = element.getClassName();

			// Skip the internal wrapper classes
			if (!IGNORED_CLASSES.contains(className)) {

				return element;
			}
		}
		return null; // Should not happen in normal application flow
	}

	public String unwrap(StackTraceElement[] stackTraceElements) {
		if (stackTraceElements == null) {
			return "null stack trace";
		}

		// Use StringWriter and PrintWriter to format the stack trace elements
		// in a way that closely mimics the standard printStackTrace() output.
		StringWriter sw = new StringWriter();
		PrintWriter pw = new PrintWriter(sw);

		// The format is typically: "\tat
		// <className>.<methodName>(<fileName>:<lineNumber>)"
		for (StackTraceElement element : stackTraceElements) {
			pw.println("\tat " + element);
		}

		// Return the accumulated string
		return sw.toString();
	}
}