import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import '../models/hike.dart';
import '../viewmodels/hike_viewmodel.dart';

class HikeConfirmationScreen extends StatefulWidget {
  final Hike hike;
  final bool isEditing;

  const HikeConfirmationScreen({
    super.key,
    required this.hike,
    required this.isEditing,
  });

  @override
  State<HikeConfirmationScreen> createState() => _HikeConfirmationScreenState();
}

class _HikeConfirmationScreenState extends State<HikeConfirmationScreen> {
  final HikeViewModel _viewModel = HikeViewModel();
  bool _isSaving = false;

  Future<void> _saveHike() async {
    setState(() {
      _isSaving = true;
    });

    try {
      if (widget.isEditing) {
        await _viewModel.updateHike(widget.hike);
      } else {
        await _viewModel.createHike(widget.hike);
      }

      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(
              widget.isEditing
                  ? 'Hike updated successfully'
                  : 'Hike saved successfully',
            ),
            backgroundColor: Colors.green,
          ),
        );
        Navigator.pop(context, true);
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text('Error: ${e.toString()}'),
            backgroundColor: Colors.red,
          ),
        );
      }
    } finally {
      if (mounted) {
        setState(() {
          _isSaving = false;
        });
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Confirm Hike Details'),
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text(
              'Please review the hike details below:',
              style: TextStyle(
                fontSize: 18,
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 24),
            _buildDetailCard(
              icon: Icons.terrain,
              title: 'Name',
              value: widget.hike.name,
            ),
            const SizedBox(height: 12),
            _buildDetailCard(
              icon: Icons.location_on,
              title: 'Location',
              value: widget.hike.location,
            ),
            const SizedBox(height: 12),
            _buildDetailCard(
              icon: Icons.calendar_today,
              title: 'Date',
              value: DateFormat('yyyy-MM-dd').format(widget.hike.date),
            ),
            const SizedBox(height: 12),
            _buildDetailCard(
              icon: Icons.local_parking,
              title: 'Parking Available',
              value: widget.hike.parkingAvailable,
            ),
            const SizedBox(height: 12),
            _buildDetailCard(
              icon: Icons.straighten,
              title: 'Length',
              value: widget.hike.length,
            ),
            const SizedBox(height: 12),
            _buildDetailCard(
              icon: Icons.trending_up,
              title: 'Difficulty',
              value: widget.hike.difficulty,
            ),
            const SizedBox(height: 12),
            if (widget.hike.description != null &&
                widget.hike.description!.isNotEmpty)
              _buildDetailCard(
                icon: Icons.description,
                title: 'Description',
                value: widget.hike.description!,
              ),
            const SizedBox(height: 32),
            Row(
              children: [
                Expanded(
                  child: OutlinedButton(
                    onPressed: _isSaving
                        ? null
                        : () {
                            Navigator.pop(context);
                          },
                    style: OutlinedButton.styleFrom(
                      padding: const EdgeInsets.symmetric(vertical: 16),
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(8),
                      ),
                    ),
                    child: const Text(
                      'Go Back',
                      style: TextStyle(fontSize: 16),
                    ),
                  ),
                ),
                const SizedBox(width: 16),
                Expanded(
                  child: ElevatedButton(
                    onPressed: _isSaving ? null : _saveHike,
                    style: ElevatedButton.styleFrom(
                      padding: const EdgeInsets.symmetric(vertical: 16),
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(8),
                      ),
                    ),
                    child: _isSaving
                        ? const SizedBox(
                            height: 20,
                            width: 20,
                            child: CircularProgressIndicator(
                              strokeWidth: 2,
                              valueColor:
                                  AlwaysStoppedAnimation<Color>(Colors.white),
                            ),
                          )
                        : Text(
                            widget.isEditing ? 'Update Hike' : 'Save Hike',
                            style: const TextStyle(fontSize: 16),
                          ),
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildDetailCard({
    required IconData icon,
    required String title,
    required String value,
  }) {
    return Card(
      elevation: 2,
      child: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Icon(icon, color: Theme.of(context).colorScheme.primary),
            const SizedBox(width: 16),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    title,
                    style: const TextStyle(
                      fontSize: 12,
                      color: Colors.grey,
                      fontWeight: FontWeight.w500,
                    ),
                  ),
                  const SizedBox(height: 4),
                  Text(
                    value,
                    style: const TextStyle(
                      fontSize: 16,
                      fontWeight: FontWeight.w500,
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}




