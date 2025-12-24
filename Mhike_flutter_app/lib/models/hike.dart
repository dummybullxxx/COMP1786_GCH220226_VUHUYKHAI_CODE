class Hike {
  final int? id;
  final String name;
  final String location;
  final DateTime date;
  final String parkingAvailable; // "Yes" or "No"
  final String length;
  final String difficulty;
  final String? description; // Optional

  Hike({
    this.id,
    required this.name,
    required this.location,
    required this.date,
    required this.parkingAvailable,
    required this.length,
    required this.difficulty,
    this.description,
  });

  // Convert Hike to Map for database storage
  // Date format: dd/MM/yyyy to match native app
  // Column name: parking_available to match native app schema
  Map<String, dynamic> toMap() {
    // Format date as dd/MM/yyyy to match native app format
    final dateStr = '${date.day.toString().padLeft(2, '0')}/${date.month.toString().padLeft(2, '0')}/${date.year}';
    
    return {
      'id': id,
      'name': name,
      'location': location,
      'date': dateStr,
      'parking_available': parkingAvailable, // Match native app column name
      'length': length,
      'difficulty': difficulty,
      'description': description ?? '',
    };
  }

  // Create Hike from Map (from database)
  // Handles both old format (ISO8601) and new format (dd/MM/yyyy)
  factory Hike.fromMap(Map<String, dynamic> map) {
    DateTime dateTime;
    String dateStr = map['date'] as String;
    
    // Try to parse as dd/MM/yyyy (native app format)
    try {
      final parts = dateStr.split('/');
      if (parts.length == 3) {
        dateTime = DateTime(
          int.parse(parts[2]), // year
          int.parse(parts[1]), // month
          int.parse(parts[0]), // day
        );
      } else {
        // Fallback to ISO8601 format
        dateTime = DateTime.parse(dateStr);
      }
    } catch (e) {
      // If parsing fails, try ISO8601 format
      try {
        dateTime = DateTime.parse(dateStr);
      } catch (e2) {
        // Last resort: use current date
        dateTime = DateTime.now();
      }
    }
    
    // Handle both parkingAvailable (old) and parking_available (new) column names
    String parking = map['parking_available'] as String? ?? 
                     map['parkingAvailable'] as String? ?? 
                     'Yes';
    
    return Hike(
      id: map['id'] as int?,
      name: map['name'] as String,
      location: map['location'] as String,
      date: dateTime,
      parkingAvailable: parking,
      length: map['length'] as String,
      difficulty: map['difficulty'] as String,
      description: map['description'] as String?,
    );
  }

  // Create a copy of Hike with updated fields
  Hike copyWith({
    int? id,
    String? name,
    String? location,
    DateTime? date,
    String? parkingAvailable,
    String? length,
    String? difficulty,
    String? description,
  }) {
    return Hike(
      id: id ?? this.id,
      name: name ?? this.name,
      location: location ?? this.location,
      date: date ?? this.date,
      parkingAvailable: parkingAvailable ?? this.parkingAvailable,
      length: length ?? this.length,
      difficulty: difficulty ?? this.difficulty,
      description: description ?? this.description,
    );
  }
}

