import '../models/hike.dart';
import '../services/database_service.dart';

class HikeViewModel {
  final DatabaseService _databaseService = DatabaseService.instance;
  List<Hike> _hikes = [];
  bool _isLoading = false;

  List<Hike> get hikes => _hikes;
  bool get isLoading => _isLoading;

  // Load all hikes
  Future<void> loadHikes() async {
    _isLoading = true;
    try {
      _hikes = await _databaseService.getAllHikes();
    } finally {
      _isLoading = false;
    }
  }

  // Search hikes by name
  Future<List<Hike>> searchHikes(String searchTerm) async {
    if (searchTerm.isEmpty) {
      return await _databaseService.getAllHikes();
    }
    return await _databaseService.searchHikesByName(searchTerm);
  }

  // Create a new hike
  Future<int> createHike(Hike hike) async {
    final id = await _databaseService.createHike(hike);
    await loadHikes(); // Refresh the list
    return id;
  }

  // Update an existing hike
  Future<void> updateHike(Hike hike) async {
    await _databaseService.updateHike(hike);
    await loadHikes(); // Refresh the list
  }

  // Delete a hike
  Future<void> deleteHike(int id) async {
    await _databaseService.deleteHike(id);
    await loadHikes(); // Refresh the list
  }

  // Delete all hikes
  Future<void> deleteAllHikes() async {
    await _databaseService.deleteAllHikes();
    await loadHikes(); // Refresh the list
  }

  // Get a single hike by id
  Future<Hike?> getHike(int id) async {
    return await _databaseService.getHike(id);
  }
}

