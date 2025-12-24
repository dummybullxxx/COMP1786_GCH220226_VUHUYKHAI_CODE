import 'package:sqflite/sqflite.dart';
import 'package:path/path.dart';
import '../models/hike.dart';

class DatabaseService {
  static final DatabaseService instance = DatabaseService._init();
  static Database? _database;

  DatabaseService._init();

  Future<Database> get database async {
    if (_database != null) return _database!;
    _database = await _initDB('appmhike.db');
    return _database!;
  }

  Future<Database> _initDB(String filePath) async {
    final dbPath = await getDatabasesPath();
    final path = join(dbPath, filePath);

    return await openDatabase(
      path,
      version: 2,
      onCreate: _createDB,
      onUpgrade: _onUpgrade,
    );
  }

  Future<void> _createDB(Database db, int version) async {
    const idType = 'INTEGER PRIMARY KEY AUTOINCREMENT';
    const textType = 'TEXT NOT NULL';
    const textTypeNullable = 'TEXT';

    await db.execute('''
      CREATE TABLE hikes (
        id $idType,
        name $textType,
        location $textType,
        date $textType,
        parking_available $textType,
        length $textType,
        difficulty $textType,
        description $textTypeNullable
      )
    ''');

    // Create observations table
    await db.execute('''
      CREATE TABLE observations (
        id $idType,
        hike_id INTEGER NOT NULL,
        observation $textType,
        time $textType,
        additional_comments $textTypeNullable,
        FOREIGN KEY(hike_id) REFERENCES hikes(id)
      )
    ''');
  }

  Future<void> _onUpgrade(Database db, int oldVersion, int newVersion) async {
    if (oldVersion < 2) {
      // Migrate from old schema to new schema
      // Check if parking_available column exists
      final tableInfo = await db.rawQuery("PRAGMA table_info(hikes)");
      final hasOldColumn = tableInfo.any((column) => column['name'] == 'parkingAvailable');
      
      if (hasOldColumn) {
        // Rename column from parkingAvailable to parking_available
        await db.execute('''
          CREATE TABLE hikes_new (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            location TEXT NOT NULL,
            date TEXT NOT NULL,
            parking_available TEXT NOT NULL,
            length TEXT NOT NULL,
            difficulty TEXT NOT NULL,
            description TEXT
          )
        ''');
        
        await db.execute('''
          INSERT INTO hikes_new (id, name, location, date, parking_available, length, difficulty, description)
          SELECT id, name, location, date, parkingAvailable, length, difficulty, description
          FROM hikes
        ''');
        
        await db.execute('DROP TABLE hikes');
        await db.execute('ALTER TABLE hikes_new RENAME TO hikes');
      }
      
      // Create observations table if it doesn't exist
      final tables = await db.rawQuery(
        "SELECT name FROM sqlite_master WHERE type='table' AND name='observations'"
      );
      if (tables.isEmpty) {
        await db.execute('''
          CREATE TABLE observations (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            hike_id INTEGER NOT NULL,
            observation TEXT NOT NULL,
            time TEXT NOT NULL,
            additional_comments TEXT,
            FOREIGN KEY(hike_id) REFERENCES hikes(id)
          )
        ''');
      }
    }
  }

  // Create a new hike
  Future<int> createHike(Hike hike) async {
    final db = await database;
    return await db.insert('hikes', hike.toMap());
  }

  // Read all hikes
  Future<List<Hike>> getAllHikes() async {
    final db = await database;
    const orderBy = 'date DESC';
    final result = await db.query('hikes', orderBy: orderBy);
    return result.map((map) => Hike.fromMap(map)).toList();
  }

  // Read a single hike by id
  Future<Hike?> getHike(int id) async {
    final db = await database;
    final maps = await db.query(
      'hikes',
      where: 'id = ?',
      whereArgs: [id],
    );

    if (maps.isNotEmpty) {
      return Hike.fromMap(maps.first);
    } else {
      return null;
    }
  }

  // Search hikes by name (partial match)
  Future<List<Hike>> searchHikesByName(String searchTerm) async {
    final db = await database;
    final result = await db.query(
      'hikes',
      where: 'name LIKE ?',
      whereArgs: ['%$searchTerm%'],
      orderBy: 'name ASC',
    );
    return result.map((map) => Hike.fromMap(map)).toList();
  }

  // Update a hike
  Future<int> updateHike(Hike hike) async {
    final db = await database;
    return await db.update(
      'hikes',
      hike.toMap(),
      where: 'id = ?',
      whereArgs: [hike.id],
    );
  }

  // Delete a hike
  Future<int> deleteHike(int id) async {
    final db = await database;
    return await db.delete(
      'hikes',
      where: 'id = ?',
      whereArgs: [id],
    );
  }

  // Delete all hikes (reset database)
  Future<int> deleteAllHikes() async {
    final db = await database;
    return await db.delete('hikes');
  }

  // Close database
  Future<void> close() async {
    final db = await database;
    await db.close();
  }
}

