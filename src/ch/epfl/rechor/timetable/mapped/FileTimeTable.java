package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static java.nio.channels.FileChannel.MapMode.READ_ONLY;

/**
 * This recorder implements TimeTable and represents the timetable of the transports in which the flattened data are stored in multiple parameters.
 * @param directory gives the math to the folder containing the data of TimeTable.
 * @param stringTable gives the table of every string needed
 * @param stations gives a buffered representation of every station
 * @param stationAliases gives a buffered representation of every station aliases
 * @param platforms gives a buffered representation of every platforms
 * @param routes gives a buffered representation of every routes
 * @param transfers gives a buffered representation of every transfer
 */
public record FileTimeTable(Path directory, List<String> stringTable, Stations stations, StationAliases stationAliases, Platforms platforms, Routes routes, Transfers transfers) implements TimeTable {
    /**
     * this methode returns an instance of FileTimeTable with the flattened data found in the folder that the path directory leads to.
     * @param directory gives the directory to the folder in which the flattened data is.
     * @return an instance of FileTimeTable
     * @throws IOException is thrown in case of an exception in getting the folder with directory.
     */
    public static TimeTable in(Path directory) throws IOException {
        Path stringsPath = directory.resolve("strings.txt");
        List<String> stringList = List.copyOf(Files.readAllLines(stringsPath, StandardCharsets.ISO_8859_1));

        ByteBuffer byteBufferStations;
        try (FileChannel canalStations = FileChannel.open(directory.resolve("stations.bin"))) {
            byteBufferStations = canalStations.map(READ_ONLY, 0, canalStations.size());
        }
        Stations stations = new BufferedStations(stringList,byteBufferStations);

        ByteBuffer byteBufferAliases;
        try (FileChannel canalAliases = FileChannel.open(directory.resolve("station-aliases.bin"))) {
            byteBufferAliases = canalAliases.map(READ_ONLY, 0, canalAliases.size());
        }
        StationAliases aliases = new BufferedStationAliases(stringList,byteBufferAliases);

        ByteBuffer byteBufferPlatforms;
        try (FileChannel canalPlatforms = FileChannel.open(directory.resolve("platforms.bin"))) {
            byteBufferPlatforms = canalPlatforms.map(READ_ONLY, 0, canalPlatforms.size());
        }
        Platforms platforms = new BufferedPlatforms(stringList,byteBufferPlatforms);

        ByteBuffer byteBufferRoutes;
        try (FileChannel canalRoutes = FileChannel.open(directory.resolve("routes.bin"))) {
            byteBufferRoutes = canalRoutes.map(READ_ONLY, 0, canalRoutes.size());
        }
        Routes routes = new BufferedRoutes(stringList, byteBufferRoutes);

        ByteBuffer byteBufferTransfers;
        try (FileChannel canalTransfers = FileChannel.open(directory.resolve("transfers.bin"))) {
            byteBufferTransfers = canalTransfers.map(READ_ONLY, 0, canalTransfers.size());
        }
        Transfers transfers = new BufferedTransfers(byteBufferTransfers);

        return new FileTimeTable(directory,stringList,stations,aliases,platforms,routes,transfers);
    }

    @Override
    public Trips tripsFor(LocalDate date) {
        Path directory = directory().resolve(date.format(DateTimeFormatter.ISO_DATE));
        ByteBuffer byteBufferTrips;

        try(FileChannel canalTrips = FileChannel.open(directory.resolve("trips.bin")))
            {
            byteBufferTrips = canalTrips.map(READ_ONLY,0, canalTrips.size());
            }
        catch (IOException e)
            {
                throw new UncheckedIOException(e);
            }
        return new BufferedTrips(stringTable,byteBufferTrips);
    }

    @Override
    public Connections connectionsFor(LocalDate date) {
        Path directory = directory().resolve(date.format(DateTimeFormatter.ISO_DATE));

        ByteBuffer byteBufferConnections;

        try(FileChannel canalConnections = FileChannel.open(directory.resolve("connections.bin")))
        {
            byteBufferConnections = canalConnections.map(READ_ONLY,0, canalConnections.size());
        }
        catch (IOException e){
            throw new UncheckedIOException(e);
        }

        ByteBuffer byteBufferSuccConnections;
        try(FileChannel canalSuccConnections = FileChannel.open(directory.resolve("connections-succ.bin")))
        {
            byteBufferSuccConnections = canalSuccConnections.map(READ_ONLY,0,canalSuccConnections.size());
        }
        catch (IOException e){
            throw new UncheckedIOException(e);
        }

        return new BufferedConnections(byteBufferConnections,byteBufferSuccConnections);
   }

}
