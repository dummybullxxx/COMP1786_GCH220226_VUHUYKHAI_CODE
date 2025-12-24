import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import '../models/hike.dart';
import '../viewmodels/hike_viewmodel.dart';
import 'hike_confirmation_screen.dart';

class AddEditHikeScreen extends StatefulWidget {
  final Hike? hike;

  const AddEditHikeScreen({super.key, this.hike});

  @override
  State<AddEditHikeScreen> createState() => _AddEditHikeScreenState();
}

class _AddEditHikeScreenState extends State<AddEditHikeScreen> {
  final _formKey = GlobalKey<FormState>();
  final _nameController = TextEditingController();
  final _locationController = TextEditingController();
  final _lengthController = TextEditingController();
  final _descriptionController = TextEditingController();
  
  DateTime _selectedDate = DateTime.now();
  String _parkingAvailable = 'Yes';
  String _difficulty = 'Easy';
  
  final List<String> _difficultyLevels = ['Easy', 'Moderate', 'Hard', 'Very Hard'];
  final HikeViewModel _viewModel = HikeViewModel();

  @override
  void initState() {
    super.initState();
    if (widget.hike != null) {
      // Editing existing hike
      _nameController.text = widget.hike!.name;
      _locationController.text = widget.hike!.location;
      _lengthController.text = widget.hike!.length;
      _descriptionController.text = widget.hike!.description ?? '';
      _selectedDate = widget.hike!.date;
      _parkingAvailable = widget.hike!.parkingAvailable;
      _difficulty = widget.hike!.difficulty;
    }
  }

  @override
  void dispose() {
    _nameController.dispose();
    _locationController.dispose();
    _lengthController.dispose();
    _descriptionController.dispose();
    super.dispose();
  }

  Future<void> _selectDate() async {
    final DateTime? picked = await showDatePicker(
      context: context,
      initialDate: _selectedDate,
      firstDate: DateTime(2000),
      lastDate: DateTime(2100),
    );
    if (picked != null && picked != _selectedDate) {
      setState(() {
        _selectedDate = picked;
      });
    }
  }

  void _navigateToConfirmation() {
    if (_formKey.currentState!.validate()) {
      // Create hike object with entered data
      final hike = Hike(
        id: widget.hike?.id,
        name: _nameController.text.trim(),
        location: _locationController.text.trim(),
        date: _selectedDate,
        parkingAvailable: _parkingAvailable,
        length: _lengthController.text.trim(),
        difficulty: _difficulty,
        description: _descriptionController.text.trim().isEmpty
            ? null
            : _descriptionController.text.trim(),
      );

      // Navigate to confirmation screen
      Navigator.push(
        context,
        MaterialPageRoute(
          builder: (context) => HikeConfirmationScreen(
            hike: hike,
            isEditing: widget.hike != null,
          ),
        ),
      ).then((result) {
        if (result == true) {
          Navigator.pop(context, true);
        }
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(widget.hike == null ? 'Add New Hike' : 'Edit Hike'),
      ),
      body: Form(
        key: _formKey,
        child: ListView(
          padding: const EdgeInsets.all(16.0),
          children: [
            // Name field (Required)
            TextFormField(
              controller: _nameController,
              decoration: const InputDecoration(
                labelText: 'Name of Hike *',
                hintText: 'e.g., Snowdon, Trosley Country Park',
                border: OutlineInputBorder(),
                prefixIcon: Icon(Icons.terrain),
              ),
              validator: (value) {
                if (value == null || value.trim().isEmpty) {
                  return 'Please enter the name of the hike';
                }
                return null;
              },
            ),
            const SizedBox(height: 16),

            // Location field (Required)
            TextFormField(
              controller: _locationController,
              decoration: const InputDecoration(
                labelText: 'Location *',
                hintText: 'Enter the location',
                border: OutlineInputBorder(),
                prefixIcon: Icon(Icons.location_on),
              ),
              validator: (value) {
                if (value == null || value.trim().isEmpty) {
                  return 'Please enter the location';
                }
                return null;
              },
            ),
            const SizedBox(height: 16),

            // Date field (Required)
            InkWell(
              onTap: _selectDate,
              child: InputDecorator(
                decoration: const InputDecoration(
                  labelText: 'Date of the Hike *',
                  border: OutlineInputBorder(),
                  prefixIcon: Icon(Icons.calendar_today),
                ),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      DateFormat('yyyy-MM-dd').format(_selectedDate),
                      style: const TextStyle(fontSize: 16),
                    ),
                    const Icon(Icons.arrow_drop_down),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 16),

            // Parking Available field (Required)
            DropdownButtonFormField<String>(
              value: _parkingAvailable,
              decoration: const InputDecoration(
                labelText: 'Parking Available *',
                border: OutlineInputBorder(),
                prefixIcon: Icon(Icons.local_parking),
              ),
              items: ['Yes', 'No'].map((String value) {
                return DropdownMenuItem<String>(
                  value: value,
                  child: Text(value),
                );
              }).toList(),
              onChanged: (String? newValue) {
                if (newValue != null) {
                  setState(() {
                    _parkingAvailable = newValue;
                  });
                }
              },
              validator: (value) {
                if (value == null || value.isEmpty) {
                  return 'Please select parking availability';
                }
                return null;
              },
            ),
            const SizedBox(height: 16),

            // Length field (Required)
            TextFormField(
              controller: _lengthController,
              decoration: const InputDecoration(
                labelText: 'Length of the Hike *',
                hintText: 'e.g., 5 km, 3.2 miles',
                border: OutlineInputBorder(),
                prefixIcon: Icon(Icons.straighten),
              ),
              keyboardType: TextInputType.text,
              validator: (value) {
                if (value == null || value.trim().isEmpty) {
                  return 'Please enter the length of the hike';
                }
                return null;
              },
            ),
            const SizedBox(height: 16),

            // Difficulty field (Required)
            DropdownButtonFormField<String>(
              value: _difficulty,
              decoration: const InputDecoration(
                labelText: 'Level of Difficulty *',
                border: OutlineInputBorder(),
                prefixIcon: Icon(Icons.trending_up),
              ),
              items: _difficultyLevels.map((String value) {
                return DropdownMenuItem<String>(
                  value: value,
                  child: Text(value),
                );
              }).toList(),
              onChanged: (String? newValue) {
                if (newValue != null) {
                  setState(() {
                    _difficulty = newValue;
                  });
                }
              },
              validator: (value) {
                if (value == null || value.isEmpty) {
                  return 'Please select difficulty level';
                }
                return null;
              },
            ),
            const SizedBox(height: 16),

            // Description field (Optional)
            TextFormField(
              controller: _descriptionController,
              decoration: const InputDecoration(
                labelText: 'Description (Optional)',
                hintText: 'Enter additional details about the hike',
                border: OutlineInputBorder(),
                prefixIcon: Icon(Icons.description),
              ),
              maxLines: 4,
            ),
            const SizedBox(height: 24),

            // Submit button
            ElevatedButton(
              onPressed: _navigateToConfirmation,
              style: ElevatedButton.styleFrom(
                padding: const EdgeInsets.symmetric(vertical: 16),
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(8),
                ),
              ),
              child: Text(
                widget.hike == null ? 'Continue to Confirmation' : 'Update Hike',
                style: const TextStyle(fontSize: 16),
              ),
            ),
          ],
        ),
      ),
    );
  }
}




